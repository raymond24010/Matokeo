package com.shule.matokeo

import java.util.Locale

/** Masomo ya shule ya msingi. Badilisha orodha hii kulingana na darasa/mtaala wa shule yako. */
val SUBJECTS = listOf(
    "Kiswahili",
    "English",
    "Hisabati",
    "Sayansi na Teknolojia",
    "Maarifa ya Jamii",
    "Uraia na Maadili"
)

val GRADES = listOf("A", "B", "C", "D", "E")

/** Kiwango cha ufaulu: wastani wa asilimia 41 au zaidi (daraja A, B au C). */
const val PASS_MARK = 41.0

fun gradeLabel(g: Int) = "Darasa la " + listOf("I", "II", "III", "IV", "V", "VI", "VII")[g - 1]

/** Daraja kwa alama za asilimia (0-100): A 81-100, B 61-80, C 41-60, D 21-40, E 0-20. */
fun gradeOf(score: Double): String = when {
    score >= 81 -> "A"
    score >= 61 -> "B"
    score >= 41 -> "C"
    score >= 21 -> "D"
    else -> "E"
}

fun fmt(x: Double): String = String.format(Locale.US, "%.1f", x)

data class StudentResult(
    val student: Student,
    val scores: Map<String, Double>,
    val total: Double,
    val average: Double,
    val grade: String,
    val position: Int
)

data class SubjectStat(
    val subject: String,
    val entered: Int,
    val average: Double,
    val highest: Double,
    val lowest: Double,
    val gradeCounts: Map<String, Int>,
    val passRate: Double
)

data class Analysis(
    val results: List<StudentResult>,
    val subjects: List<SubjectStat>,
    val schoolAverage: Double,
    val passRate: Double,
    val boysAverage: Double?,
    val girlsAverage: Double?,
    val gradeCounts: Map<String, Int>,
    val needsHelp: List<StudentResult>
)

/**
 * Huchambua matokeo ya mtihani mmoja.
 * Mwanafunzi asiye na alama yoyote hahesabiwi. Wastani = jumla / idadi ya masomo yaliyoingizwa.
 */
fun analyze(students: List<Student>, scores: Map<Pair<Long, String>, Double>): Analysis {
    val raw = students.mapNotNull { s ->
        val m = SUBJECTS.mapNotNull { sub -> scores[Pair(s.id, sub)]?.let { sub to it } }.toMap()
        if (m.isEmpty()) null else Triple(s, m, m.values.sum())
    }.map { (s, m, total) ->
        val avg = total / m.size
        Triple(s, m, Pair(total, avg))
    }.sortedByDescending { it.third.second }

    // Nafasi: wenye wastani sawa wanapata nafasi moja (1,2,2,4)
    val results = mutableListOf<StudentResult>()
    raw.forEachIndexed { i, (s, m, ta) ->
        val avg = ta.second
        val pos = if (i > 0 && results[i - 1].average == avg) results[i - 1].position else i + 1
        results += StudentResult(s, m, ta.first, avg, gradeOf(avg), pos)
    }

    val subjectStats = SUBJECTS.map { sub ->
        val vals = results.mapNotNull { it.scores[sub] }
        if (vals.isEmpty()) {
            SubjectStat(sub, 0, 0.0, 0.0, 0.0, GRADES.associateWith { 0 }, 0.0)
        } else {
            val counts = GRADES.associateWith { g -> vals.count { gradeOf(it) == g } }
            SubjectStat(
                sub, vals.size, vals.average(), vals.max(), vals.min(), counts,
                vals.count { it >= PASS_MARK } * 100.0 / vals.size
            )
        }
    }

    val schoolAvg = if (results.isEmpty()) 0.0 else results.map { it.average }.average()
    val pass = if (results.isEmpty()) 0.0 else results.count { it.average >= PASS_MARK } * 100.0 / results.size
    val boys = results.filter { it.student.sex == "ME" }.map { it.average }
    val girls = results.filter { it.student.sex == "KE" }.map { it.average }

    return Analysis(
        results = results,
        subjects = subjectStats,
        schoolAverage = schoolAvg,
        passRate = pass,
        boysAverage = if (boys.isEmpty()) null else boys.average(),
        girlsAverage = if (girls.isEmpty()) null else girls.average(),
        gradeCounts = GRADES.associateWith { g -> results.count { it.grade == g } },
        needsHelp = results.filter { it.average < PASS_MARK }
    )
}

private fun csvCell(s: String) = "\"" + s.replace("\"", "\"\"") + "\""

/** Huunda CSV (inafunguka Excel) ya matokeo ya mtihani. */
fun toCsv(exam: Exam, a: Analysis): String {
    val sb = StringBuilder()
    sb.append(csvCell("${exam.name} - ${gradeLabel(exam.grade)} - Muhula ${exam.term}, ${exam.year}")).append('\n')
    sb.append("Nafasi,Jina,Jinsia,").append(SUBJECTS.joinToString(",") { csvCell(it) })
        .append(",Jumla,Wastani,Daraja\n")
    for (r in a.results) {
        sb.append(r.position).append(',').append(csvCell(r.student.name)).append(',')
            .append(r.student.sex).append(',')
        sb.append(SUBJECTS.joinToString(",") { sub -> r.scores[sub]?.let { fmt(it) } ?: "" })
        sb.append(',').append(fmt(r.total)).append(',').append(fmt(r.average)).append(',')
            .append(r.grade).append('\n')
    }
    sb.append('\n').append("Wastani wa shule,").append(fmt(a.schoolAverage)).append('\n')
    sb.append("Ufaulu (%),").append(fmt(a.passRate)).append('\n')
    sb.append("Somo,Wastani,Juu,Chini,A,B,C,D,E\n")
    for (s in a.subjects) {
        sb.append(csvCell(s.subject)).append(',').append(fmt(s.average)).append(',')
            .append(fmt(s.highest)).append(',').append(fmt(s.lowest))
        GRADES.forEach { g -> sb.append(',').append(s.gradeCounts[g] ?: 0) }
        sb.append('\n')
    }
    return sb.toString()
}
