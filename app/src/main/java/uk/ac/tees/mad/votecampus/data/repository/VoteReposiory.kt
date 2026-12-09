package uk.ac.tees.mad.votecampus.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.data.model.Vote
import uk.ac.tees.mad.votecampus.data.model.VoteCount

class VoteRepository {

    private val db = Firebase.firestore
    private val pollsCol = db.collection("polls")
    private val votesCol = db.collection("votes")

    fun getActivePolls(): Flow<List<Poll>> = callbackFlow {
        val listener = pollsCol
            .whereEqualTo("active", true)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                trySend(snap?.documents?.mapNotNull { d ->
                    d.toObject(Poll::class.java)?.copy(id = d.id)
                } ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    fun getAllPolls(): Flow<List<Poll>> = callbackFlow {
        val listener = pollsCol
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                trySend(snap?.documents?.mapNotNull { d ->
                    d.toObject(Poll::class.java)?.copy(id = d.id)
                } ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    fun getPollResults(pollId: String): Flow<List<VoteCount>> = callbackFlow {
        val listener = votesCol
            .whereEqualTo("pollId", pollId)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                val votes = snap?.documents?.mapNotNull { d -> d.toObject(Vote::class.java) } ?: emptyList()
                val total = votes.size.toFloat().coerceAtLeast(1f)
                trySend(
                    votes.groupBy { it.selectedOption }
                        .map { (opt, list) -> VoteCount(opt, list.size, (list.size / total) * 100f) }
                        .sortedByDescending { it.count }
                )
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPoll(poll: Poll): Result<String> = try {
        val ref = pollsCol.add(poll.copy(createdAt = System.currentTimeMillis())).await()
        Result.success(ref.id)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun updatePoll(poll: Poll): Result<Unit> = try {
        pollsCol.document(poll.id).set(poll).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun togglePollActive(pollId: String, active: Boolean): Result<Unit> = try {
        pollsCol.document(pollId).update("active", active).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deletePoll(pollId: String): Result<Unit> = try {
        pollsCol.document(pollId).delete().await()
        val votes = votesCol.whereEqualTo("pollId", pollId).get().await()
        votes.documents.forEach { it.reference.delete() }
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun submitVote(vote: Vote): Result<Unit> = try {
        votesCol.document("${vote.userId}_${vote.pollId}").set(vote).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun hasUserVoted(userId: String, pollId: String): Boolean = try {
        votesCol.document("${userId}_${pollId}").get().await().exists()
    } catch (e: Exception) { false }

    suspend fun getPoll(pollId: String): Poll? = try {
        val d = pollsCol.document(pollId).get().await()
        d.toObject(Poll::class.java)?.copy(id = d.id)
    } catch (e: Exception) { null }

    suspend fun getVoteCountForPoll(pollId: String): Int = try {
        votesCol.whereEqualTo("pollId", pollId).get().await().size()
    } catch (e: Exception) { 0 }
}
