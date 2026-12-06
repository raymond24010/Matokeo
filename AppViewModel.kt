package com.shule.matokeo

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Db(app)

    var students by mutableStateOf(db.students()); private set
    var exams by mutableStateOf(db.exams()); private set

    /** Alama za mtihani uliofunguliwa sasa. */
    var scores by mutableStateOf<Map<Pair<Long, String>, Double>>(emptyMap()); private set
    private var openExamId: Long? = null

    fun addStudent(name: String, sex: String, grade: Int) {
        db.addStudent(name.trim(), sex, grade)
        students = db.students()
    }

    /** Mistari mingi: "Jina" au "Jina, ME" / "Jina, KE". */
    fun addStudentsBulk(text: String, defaultSex: String, grade: Int): Int {
        var n = 0
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val idx = line.lastIndexOf(',')
            var name = line
            var sex = defaultSex
            if (idx > 0) {
                val tail = line.substring(idx + 1).trim().uppercase()
                if (tail == "ME" || tail == "M") { sex = "ME"; name = line.substring(0, idx).trim() }
                else if (tail == "KE" || tail == "F") { sex = "KE"; name = line.substring(0, idx).trim() }
            }
            if (name.isNotEmpty()) { db.addStudent(name, sex, grade); n++ }
        }
        students = db.students()
        return n
    }

    fun deleteStudent(id: Long) {
        db.deleteStudent(id)
        students = db.students()
        openExamId?.let { scores = db.scores(it) }
    }

    fun addExam(name: String, grade: Int, term: Int, year: Int) {
        db.addExam(name.trim(), grade, term, year)
        exams = db.exams()
    }

    fun deleteExam(id: Long) {
        db.deleteExam(id)
        exams = db.exams()
        if (openExamId == id) { openExamId = null; scores = emptyMap() }
    }

    fun openExam(id: Long) {
        openExamId = id
        scores = db.scores(id)
    }

    fun setScore(examId: Long, studentId: Long, subject: String, score: Double?) {
        db.setScore(examId, studentId, subject, score)
        val key = Pair(studentId, subject)
        scores = if (score == null) scores - key else scores + (key to score)
    }
}
