package com.example.pothole.data

import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileReportRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val lat = 39.68
    private val lon = -75.75
    private val seed = File("src/main/assets/reports.json").readText()
    private val file by lazy { File(tmp.root, "reports.json") }

    private fun repository(userId: String = "me") =
        FileReportRepository(file, seedJson = { seed }, currentUserId = userId)

    private suspend fun voteFix(id: String, voters: Int) {
        repeat(voters) { index -> repository("voter-$index").toggleFixInProgress(id) }
    }

    private suspend fun voteResolved(id: String, voters: Int) {
        repeat(voters) { index -> repository("resolved-$index").toggleResolved(id) }
    }

    @Test
    fun seedReportsAreSortedWithPrototypeDistances() = runBlocking {
        val distances = repository().nearbyReports(lat, lon).first().map { it.distanceMilesFrom(lat, lon) }
        val expected = listOf(2.0, 2.2, 4.0, 4.1, 4.3, 4.7, 5.4)
        assertEquals(expected.size, distances.size)
        expected.zip(distances).forEach { (want, got) -> assertEquals(want, got, 0.05) }
    }

    @Test
    fun submittedReportSurvivesRestart() = runBlocking {
        assertTrue(repository().myReports().first().isEmpty())
        val saved = repository().submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))

        val reopened = repository()
        assertEquals(listOf(saved), reopened.myReports().first())
        assertEquals(8, reopened.nearbyReports(lat, lon).first().size)
    }

    @Test
    fun confirmSurvivesRestart() = runBlocking {
        repository().confirm("1")
        val saved = repository().report("1").first()
        assertEquals(13, saved?.confirmations)
        assertEquals(listOf("me"), saved?.confirmedBy)
    }

    @Test
    fun confirmingAgainRemovesTheConfirmation() = runBlocking {
        val repo = repository()
        repo.confirm("1")
        repo.confirm("1")
        val saved = repository().report("1").first()
        assertEquals(12, saved?.confirmations)
        assertTrue(saved!!.confirmedBy.isEmpty())
        assertTrue(saved.canBeConfirmedBy("me"))
    }

    @Test
    fun removedConfirmationCanBeAddedAgain() = runBlocking {
        val repo = repository()
        repo.confirm("1")
        repo.confirm("1")
        repo.confirm("1")
        val saved = repo.report("1").first()
        assertEquals(13, saved?.confirmations)
        assertEquals(listOf("me"), saved?.confirmedBy)
    }

    @Test
    fun userCannotConfirmOwnReport() = runBlocking {
        val repo = repository()
        val saved = repo.submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))
        repo.confirm(saved.id)
        val reopened = repository().report(saved.id).first()
        assertEquals(0, reopened?.confirmations)
        assertEquals(ReportStatus.Reported, reopened?.status)
        assertTrue(reopened!!.confirmedBy.isEmpty())
        assertFalse(reopened.canBeConfirmedBy("me"))
    }

    @Test
    fun seedStatusFollowsExistingConfirmations() = runBlocking {
        assertEquals(ReportStatus.Confirmed, repository().report("1").first()?.status)
        assertEquals(ReportStatus.Reported, repository().report("2").first()?.status)
    }

    @Test
    fun oneConfirmationMarksTheReportConfirmed() = runBlocking {
        val saved = repository("owner").submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))
        assertEquals(ReportStatus.Reported, saved.status)

        repository("neighbor").confirm(saved.id)
        val pending = repository().report(saved.id).first()
        assertEquals(1, pending?.confirmations)
        assertEquals(ReportStatus.Reported, pending?.status)
        assertEquals(listOf("Confirmed report under review"), pending?.reviewsInProgress())

        repeat(COMMUNITY_STATUS_THRESHOLD - 1) { index ->
            repository("neighbor-$index").confirm(saved.id)
        }
        assertEquals(ReportStatus.Confirmed, repository().report(saved.id).first()?.status)

        repository("neighbor").confirm(saved.id)
        val dropped = repository().report(saved.id).first()
        assertEquals(ReportStatus.Reported, dropped?.status)
        assertEquals(listOf("Confirmed report under review"), dropped?.reviewsInProgress())
    }

    @Test
    fun repairStatusRequiresTenDistinctVotes() = runBlocking {
        voteFix("2", COMMUNITY_STATUS_THRESHOLD - 1)
        val pending = repository().report("2").first()
        assertEquals(ReportStatus.Reported, pending?.status)
        assertEquals(
            listOf("Confirmed report under review", "Repair in progress under review"),
            pending?.reviewsInProgress(),
        )

        repository("voter-${COMMUNITY_STATUS_THRESHOLD - 1}").toggleFixInProgress("2")
        val inRepair = repository().report("2").first()
        assertEquals(COMMUNITY_STATUS_THRESHOLD, inRepair?.fixInProgressBy?.size)
        assertEquals(ReportStatus.InRepair, inRepair?.status)
        assertEquals("Under repair", inRepair?.status?.label)
        assertTrue(inRepair!!.reviewsInProgress().isEmpty())

        repository("voter-0").toggleFixInProgress("2")
        val dropped = repository().report("2").first()
        assertEquals(ReportStatus.Confirmed, dropped?.status)
        assertEquals(COMMUNITY_STATUS_THRESHOLD, dropped?.confirmations)
        assertTrue(dropped!!.confirmedBy.contains("voter-0"))
        assertEquals(listOf("Repair in progress under review"), dropped.reviewsInProgress())
    }

    @Test
    fun resolvedStatusRequiresTenVotesAndOutranksRepair() = runBlocking {
        voteFix("2", COMMUNITY_STATUS_THRESHOLD)
        voteResolved("2", COMMUNITY_STATUS_THRESHOLD)
        assertEquals(ReportStatus.Resolved, repository().report("2").first()?.status)

        repository("resolved-0").toggleResolved("2")
        val reopened = repository().report("2").first()
        assertEquals(ReportStatus.InRepair, reopened?.status)
        assertEquals(listOf("Resolved under review"), reopened?.reviewsInProgress())
        assertEquals(COMMUNITY_STATUS_THRESHOLD, reopened?.confirmations)
    }

    @Test
    fun neighborCannotVoteForRepairAndResolvedTogether() = runBlocking {
        val repo = repository()
        repo.toggleFixInProgress("2")
        repo.toggleResolved("2")
        val resolved = repository().report("2").first()
        assertTrue(resolved!!.fixInProgressBy.isEmpty())
        assertEquals(listOf("me"), resolved.resolvedBy)
        assertEquals(ReportStatus.Reported, resolved.status)
        assertEquals(listOf("me"), resolved.confirmedBy)
        assertEquals(
            listOf("Confirmed report under review", "Resolved under review"),
            resolved.reviewsInProgress(),
        )

        repo.toggleFixInProgress("2")
        val repairing = repository().report("2").first()
        assertEquals(listOf("me"), repairing?.fixInProgressBy)
        assertTrue(repairing!!.resolvedBy.isEmpty())
        assertEquals(
            listOf("Confirmed report under review", "Repair in progress under review"),
            repairing.reviewsInProgress(),
        )
        assertEquals(ReportStatus.Confirmed, repo.report("1").first()?.status)
    }

    @Test
    fun repairVoteConfirmsAndUnclickKeepsTheConfirmation() = runBlocking {
        val repo = repository()
        repo.toggleFixInProgress("2")
        val marked = repo.report("2").first()
        assertEquals(1, marked?.confirmations)
        assertEquals(listOf("me"), marked?.confirmedBy)

        repo.toggleFixInProgress("2")
        val cleared = repository().report("2").first()
        assertTrue(cleared!!.fixInProgressBy.isEmpty())
        assertEquals(listOf("me"), cleared.confirmedBy)
        assertEquals(1, cleared.confirmations)
    }

    @Test
    fun ownerRepairVoteLeavesTheirConfirmationUntouched() = runBlocking {
        val repo = repository()
        val saved = repo.submit(Report(issueType = "Pothole", latitude = lat, longitude = lon))
        repo.toggleFixInProgress(saved.id)
        val marked = repository().report(saved.id).first()
        assertEquals(listOf("me"), marked?.fixInProgressBy)
        assertEquals(0, marked?.confirmations)
        assertTrue(marked!!.confirmedBy.isEmpty())
        assertFalse(marked.canBeConfirmedBy("me"))
    }

    @Test
    fun resolvedVoteLeavesSeeThisTooUntouched() = runBlocking {
        val repo = repository("neighbor")
        val before = repo.report("2").first()
        repo.toggleResolved("2")
        val marked = repo.report("2").first()
        assertEquals(before?.confirmations, marked?.confirmations)
        assertEquals(before?.confirmedBy, marked?.confirmedBy)
        assertEquals(listOf("neighbor"), marked?.resolvedBy)

        repo.confirm("2")
        val stillConfirmed = repo.report("2").first()
        assertEquals(listOf("neighbor"), stillConfirmed?.confirmedBy)
        assertEquals(listOf("neighbor"), stillConfirmed?.resolvedBy)
        assertEquals((before?.confirmations ?: 0) + 1, stillConfirmed?.confirmations)
    }

    @Test
    fun repairVoteBlocksUnconfirming() = runBlocking {
        val repo = repository("neighbor")
        repo.toggleFixInProgress("2")
        repo.confirm("2")
        val saved = repo.report("2").first()
        assertEquals(1, saved?.confirmations)
        assertEquals(listOf("neighbor"), saved?.confirmedBy)
        assertEquals(listOf("neighbor"), saved?.fixInProgressBy)
    }

    @Test
    fun repairVoteDoesNotConfirmTwice() = runBlocking {
        val repo = repository("neighbor")
        repo.confirm("2")
        repo.toggleFixInProgress("2")
        val saved = repo.report("2").first()
        assertEquals(1, saved?.confirmations)
        assertEquals(listOf("neighbor"), saved?.confirmedBy)
        assertEquals(listOf("neighbor"), saved?.fixInProgressBy)
    }

    @Test
    fun oneNeighborCountsOnceAndLeavesOtherReportsAlone() = runBlocking {
        val repo = repository()
        repo.toggleFixInProgress("2")
        repo.toggleFixInProgress("2")
        repo.toggleResolved("2")
        assertEquals(ReportStatus.Reported, repo.report("2").first()?.status)
        assertTrue(repo.report("2").first()!!.fixInProgressBy.isEmpty())
        assertEquals(listOf("me"), repo.report("2").first()?.resolvedBy)
        assertEquals(ReportStatus.Confirmed, repo.report("1").first()?.status)
    }

    @Test
    fun oldStatusNamesAreReplacedByVoteTotals() {
        val json = """
            [
              {"id":"9","issueType":"Pothole","latitude":1,"longitude":2,"status":"Active","confirmations":0},
              {"id":"8","issueType":"Pothole","latitude":1,"longitude":2,"status":"InReview","confirmations":2},
              {"id":"7","issueType":"Pothole","latitude":1,"longitude":2,"status":"FixInProgress","confirmations":1}
            ]
        """.trimIndent()
        val reports = parseReports(json)
        assertEquals(ReportStatus.Reported, reports[0].status)
        assertEquals(ReportStatus.Reported, reports[1].status)
        assertEquals(listOf("Confirmed report under review"), reports[1].reviewsInProgress())
        assertEquals(ReportStatus.Reported, reports[2].status)
    }
}
