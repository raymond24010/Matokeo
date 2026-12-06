package com.shule.matokeo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Student(val id: Long, val name: String, val sex: String, val grade: Int)
data class Exam(val id: Long, val name: String, val grade: Int, val term: Int, val year: Int)

/** Hifadhi ya data ndani ya simu (SQLite). Hakuna intaneti inayohitajika. */
class Db(context: Context) : SQLiteOpenHelper(context, "matokeo.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE students(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, sex TEXT NOT NULL, grade INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE exams(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, grade INTEGER NOT NULL, " +
                "term INTEGER NOT NULL, year INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE scores(" +
                "exam_id INTEGER NOT NULL, student_id INTEGER NOT NULL, " +
                "subject TEXT NOT NULL, score REAL NOT NULL, " +
                "PRIMARY KEY(exam_id, student_id, subject), " +
                "FOREIGN KEY(exam_id) REFERENCES exams(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    // ---------- Wanafunzi ----------
    fun students(): List<Student> {
        val out = mutableListOf<Student>()
        readableDatabase.rawQuery(
            "SELECT id, name, sex, grade FROM students ORDER BY grade, name COLLATE NOCASE", null
        ).use { c ->
            while (c.moveToNext()) out += Student(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3))
        }
        return out
    }

    fun addStudent(name: String, sex: String, grade: Int) {
        val v = ContentValues().apply {
            put("name", name); put("sex", sex); put("grade", grade)
        }
        writableDatabase.insert("students", null, v)
    }

    fun deleteStudent(id: Long) {
        writableDatabase.delete("students", "id=?", arrayOf(id.toString()))
    }

    // ---------- Mitihani ----------
    fun exams(): List<Exam> {
        val out = mutableListOf<Exam>()
        readableDatabase.rawQuery(
            "SELECT id, name, grade, term, year FROM exams ORDER BY year DESC, term DESC, id DESC", null
        ).use { c ->
            while (c.moveToNext())
                out += Exam(c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getInt(4))
        }
        return out
    }

    fun addExam(name: String, grade: Int, term: Int, year: Int) {
        val v = ContentValues().apply {
            put("name", name); put("grade", grade); put("term", term); put("year", year)
        }
        writableDatabase.insert("exams", null, v)
    }

    fun deleteExam(id: Long) {
        writableDatabase.delete("exams", "id=?", arrayOf(id.toString()))
    }

    // ---------- Alama ----------
    /** Ramani ya (studentId, somo) -> alama. */
    fun scores(examId: Long): Map<Pair<Long, String>, Double> {
        val out = mutableMapOf<Pair<Long, String>, Double>()
        readableDatabase.rawQuery(
            "SELECT student_id, subject, score FROM scores WHERE exam_id=?", arrayOf(examId.toString())
        ).use { c ->
            while (c.moveToNext()) out[Pair(c.getLong(0), c.getString(1))] = c.getDouble(2)
        }
        return out
    }

    /** score = null inafuta alama iliyokuwepo. */
    fun setScore(examId: Long, studentId: Long, subject: String, score: Double?) {
        if (score == null) {
            writableDatabase.delete(
                "scores", "exam_id=? AND student_id=? AND subject=?",
                arrayOf(examId.toString(), studentId.toString(), subject)
            )
        } else {
            val v = ContentValues().apply {
                put("exam_id", examId); put("student_id", studentId)
                put("subject", subject); put("score", score)
            }
            writableDatabase.insertWithOnConflict("scores", null, v, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }
}
