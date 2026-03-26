package com.example.lab7

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

class UpdateCourseActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra("courseID") ?: ""
        val name = intent.getStringExtra("courseName") ?: ""
        val dur = intent.getStringExtra("courseDuration") ?: ""
        val desc = intent.getStringExtra("courseDescription") ?: ""

        setContent {
            MaterialTheme {
                val nameState = remember { mutableStateOf(name) }
                val durState = remember { mutableStateOf(dur) }
                val descState = remember { mutableStateOf(desc) }
                val context = LocalContext.current

                Scaffold(topBar = { TopAppBar(title = { Text("Update Course") }) }) { padding ->
                    Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                        TextField(value = nameState.value, onValueChange = { nameState.value = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        TextField(value = durState.value, onValueChange = { durState.value = it }, label = { Text("Duration") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        TextField(value = descState.value, onValueChange = { descState.value = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(onClick = {
                            val db = FirebaseFirestore.getInstance()
                            val updated = Course(id, nameState.value, durState.value, descState.value)
                            db.collection("Courses").document(id).set(updated).addOnSuccessListener {
                                Toast.makeText(context, "Updated!", Toast.LENGTH_SHORT).show()
                                context.startActivity(Intent(context, CourseDetailsActivity::class.java))
                                finish()
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Update Data") }
                    }
                }
            }
        }
    }
}