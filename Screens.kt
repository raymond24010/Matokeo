package com.shule.matokeo

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Calendar

// ====================== Mzizi wa app ======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatokeoApp(vm: AppViewModel = viewModel()) {
    MaterialTheme {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var openExamId by rememberSaveable { mutableStateOf<Long?>(null) }
        val openExam = vm.exams.firstOrNull { it.id == openExamId }

        BackHandler(enabled = openExam != null) { openExamId = null }

        if (openExam != null) {
            ExamScreen(vm, openExam) { openExamId = null }
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(title = { Text(if (tab == 0) "Wanafunzi" else "Mitihani") })
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = tab == 0, onClick = { tab = 0 },
                            icon = { Text("👩‍🎓") }, label = { Text("Wanafunzi") }
                        )
                        NavigationBarItem(
                            selected = tab == 1, onClick = { tab = 1 },
                            icon = { Text("📝") }, label = { Text("Mitihani") }
                        )
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    if (tab == 0) StudentsScreen(vm)
                    else ExamsScreen(vm) { id ->
                        vm.openExam(id)
                        openExamId = id
                    }
                }
            }
        }
    }
}

// ====================== Vipengele vidogo ======================

@Composable
fun ClassChips(selected: Int?, allowAll: Boolean, onSelect: (Int?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (allowAll) {
            FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("Zote") })
        }
        (1..7).forEach { g ->
            FilterChip(selected = selected == g, onClick = { onSelect(g) }, label = { Text("Darasa $g") })
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text, fontWeight = FontWeight.Bold, fontSize = 16.sp,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

// ====================== Wanafunzi ======================

@Composable
fun StudentsScreen(vm: AppViewModel) {
    var filter by rememberSaveable { mutableStateOf<Int?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Student?>(null) }
    val list = vm.students.filter { filter == null || it.grade == filter }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ClassChips(filter, true) { filter = it }
            Text(
                "Jumla: ${list.size}  (ME ${list.count { it.sex == "ME" }}, KE ${list.count { it.sex == "KE" }})",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (list.isEmpty()) {
                Text("Hakuna wanafunzi bado. Bonyeza + kuongeza.", Modifier.padding(16.dp))
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)) {
                items(list, key = { it.id }) { s ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(s.name, fontWeight = FontWeight.Medium)
                            Text(
                                "${gradeLabel(s.grade)} • ${s.sex}",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { toDelete = s }) {
                            Icon(Icons.Default.Delete, contentDescription = "Futa")
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Ongeza") }
    }

    if (showAdd) AddStudentsDialog(vm, filter ?: 1) { showAdd = false }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Futa mwanafunzi?") },
            text = { Text("${s.name} na alama zake zote zitafutwa.") },
            confirmButton = { TextButton(onClick = { vm.deleteStudent(s.id); toDelete = null }) { Text("Futa") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Ghairi") } }
        )
    }
}

@Composable
fun AddStudentsDialog(vm: AppViewModel, initialGrade: Int, onDismiss: () -> Unit) {
    var names by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("ME") }
    var grade by remember { mutableStateOf(initialGrade) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ongeza wanafunzi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = names, onValueChange = { names = it },
                    label = { Text("Majina (jina moja kila mstari)") },
                    placeholder = { Text("Asha Juma, KE\nHamisi Ali, ME") },
                    minLines = 3, modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Jinsia chaguo-msingi kwa mistari isiyo na ME/KE:",
                    fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = sex == "ME", onClick = { sex = "ME" }, label = { Text("ME (mvulana)") })
                    FilterChip(selected = sex == "KE", onClick = { sex = "KE" }, label = { Text("KE (msichana)") })
                }
                Text("Darasa:", fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                ClassChips(grade, false) { grade = it ?: grade }
            }
        },
        confirmButton = {
            TextButton(
                enabled = names.isNotBlank(),
                onClick = { vm.addStudentsBulk(names, sex, grade); onDismiss() }
            ) { Text("Hifadhi") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Ghairi") } }
    )
}

// ====================== Mitihani ======================

@Composable
fun ExamsScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Exam?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (vm.exams.isEmpty()) {
            Text("Hakuna mtihani bado. Bonyeza + kuunda mtihani.", Modifier.padding(16.dp))
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 12.dp, end = 12.dp, top = 8.dp, bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vm.exams, key = { it.id }) { e ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(e.name, fontWeight = FontWeight.Bold)
                            Text(
                                "${gradeLabel(e.grade)} • Muhula ${e.term} • ${e.year}",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onOpen(e.id) }) { Text("Fungua") }
                        IconButton(onClick = { toDelete = e }) {
                            Icon(Icons.Default.Delete, contentDescription = "Futa")
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Ongeza") }
    }

    if (showAdd) AddExamDialog(vm) { showAdd = false }

    toDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Futa mtihani?") },
            text = { Text("\"${e.name}\" na alama zake zote zitafutwa.") },
            confirmButton = { TextButton(onClick = { vm.deleteExam(e.id); toDelete = null }) { Text("Futa") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Ghairi") } }
        )
    }
}

@Composable
fun AddExamDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val thisYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf(1) }
    var term by remember { mutableStateOf(1) }
    var year by remember { mutableStateOf(thisYear.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mtihani mpya") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Jina (mf. Mtihani wa Mwisho wa Muhula)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Darasa:", fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                ClassChips(grade, false) { grade = it ?: grade }
                Text("Muhula:", fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = term == 1, onClick = { term = 1 }, label = { Text("Muhula 1") })
                    FilterChip(selected = term == 2, onClick = { term = 2 }, label = { Text("Muhula 2") })
                }
                OutlinedTextField(
                    value = year, onValueChange = { v -> year = v.filter { it.isDigit() }.take(4) },
                    label = { Text("Mwaka") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && year.length == 4,
                onClick = { vm.addExam(name, grade, term, year.toInt()); onDismiss() }
            ) { Text("Hifadhi") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Ghairi") } }
    )
}

// ====================== Mtihani mmoja: alama + uchambuzi ======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(vm: AppViewModel, exam: Exam, onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exam.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Rudi")
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Weka alama") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Uchambuzi") })
            }
            if (tab == 0) MarksTab(vm, exam) else AnalysisTab(vm, exam)
        }
    }
}

@Composable
fun MarksTab(vm: AppViewModel, exam: Exam) {
    var subject by rememberSaveable { mutableStateOf(SUBJECTS.first()) }
    val classStudents = vm.students.filter { it.grade == exam.grade }
    val entered = classStudents.count { vm.scores.containsKey(Pair(it.id, subject)) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SUBJECTS.forEach { sub ->
                FilterChip(selected = subject == sub, onClick = { subject = sub }, label = { Text(sub) })
            }
        }
        Text(
            "$subject — zimeingizwa $entered/${classStudents.size} (alama 0–100)",
            modifier = Modifier.padding(horizontal = 16.dp), fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (classStudents.isEmpty()) {
            Text(
                "Hakuna wanafunzi wa ${gradeLabel(exam.grade)}. Waongeze kwenye kichupo cha Wanafunzi.",
                Modifier.padding(16.dp)
            )
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)) {
            items(classStudents, key = { "${it.id}-$subject" }) { s ->
                val saved = vm.scores[Pair(s.id, subject)]
                var text by remember(s.id, subject) {
                    mutableStateOf(saved?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.name, Modifier.weight(1f))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { v ->
                            val clean = v.filter { it.isDigit() || it == '.' }.take(5)
                            if (clean.isEmpty()) {
                                text = ""
                                vm.setScore(exam.id, s.id, subject, null)
                            } else {
                                val d = clean.toDoubleOrNull()
                                if (d != null && d in 0.0..100.0) {
                                    text = clean
                                    vm.setScore(exam.id, s.id, subject, d)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.width(96.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnalysisTab(vm: AppViewModel, exam: Exam) {
    val ctx = LocalContext.current
    val classStudents = vm.students.filter { it.grade == exam.grade }
    val a = remember(vm.scores, classStudents) { analyze(classStudents, vm.scores) }

    if (a.results.isEmpty()) {
        Text("Weka alama kwanza ili kuona uchambuzi.", Modifier.padding(16.dp))
        return
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // ---- Muhtasari ----
        item {
            SectionTitle("Muhtasari")
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Waliofanya mtihani: ${a.results.size} kati ya ${classStudents.size}")
                    Text("Wastani wa darasa: ${fmt(a.schoolAverage)}% (daraja ${gradeOf(a.schoolAverage)})")
                    Text("Ufaulu (wastani ≥ ${PASS_MARK.toInt()}): ${fmt(a.passRate)}%")
                    Text("Wavulana (ME): " + (a.boysAverage?.let { fmt(it) + "%" } ?: "—"))
                    Text("Wasichana (KE): " + (a.girlsAverage?.let { fmt(it) + "%" } ?: "—"))
                }
            }
        }
        // ---- Mgawanyo wa daraja ----
        item {
            SectionTitle("Mgawanyo wa daraja (wastani)")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                GRADES.forEach { g ->
                    Card { Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(g, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${a.gradeCounts[g] ?: 0}")
                    } }
                }
            }
        }
        // ---- Masomo ----
        item { SectionTitle("Matokeo kwa somo") }
        items(a.subjects.filter { it.entered > 0 }, key = { it.subject }) { s ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.subject, fontWeight = FontWeight.Medium)
                        Text("${fmt(s.average)}%", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (s.average / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    )
                    Text(
                        "Juu ${fmt(s.highest)} • Chini ${fmt(s.lowest)} • Ufaulu ${fmt(s.passRate)}%",
                        fontSize = 12.sp
                    )
                    Text(
                        GRADES.joinToString("  ") { g -> "$g:${s.gradeCounts[g] ?: 0}" },
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // ---- Nafasi ----
        item { SectionTitle("Orodha ya nafasi") }
        items(a.results, key = { it.student.id }) { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${r.position}.", Modifier.width(32.dp), fontWeight = FontWeight.Bold)
                Column(Modifier.weight(1f)) {
                    Text(r.student.name)
                    Text(
                        "Jumla ${fmt(r.total)} • Masomo ${r.scores.size}",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("${fmt(r.average)}%  ${r.grade}", fontWeight = FontWeight.Bold)
            }
        }
        // ---- Wanaohitaji msaada ----
        if (a.needsHelp.isNotEmpty()) {
            item {
                SectionTitle("Wanaohitaji msaada wa ziada (wastani chini ya ${PASS_MARK.toInt()})")
                Text(a.needsHelp.joinToString(", ") { it.student.name })
            }
        }
        // ---- Tuma ----
        item {
            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Matokeo - ${exam.name}")
                        putExtra(Intent.EXTRA_TEXT, toCsv(exam, a))
                    }
                    ctx.startActivity(Intent.createChooser(send, "Tuma matokeo (CSV)"))
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) { Text("Tuma matokeo (CSV / WhatsApp / Barua pepe)") }
        }
    }
}
