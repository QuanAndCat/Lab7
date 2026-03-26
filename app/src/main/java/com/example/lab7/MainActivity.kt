package com.example.lab7

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Firebase Add Data", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Color.White) },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4CAF50))
                        )
                    }
                ) { padding ->
                    FirebaseUI(LocalContext.current, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(context: Context, modifier: Modifier = Modifier) {
    val courseName = remember { mutableStateOf("") }
    val courseDuration = remember { mutableStateOf("") }
    val courseDescription = remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        TextField(value = courseName.value, onValueChange = { courseName.value = it }, placeholder = { Text("Enter course name") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))
        TextField(value = courseDuration.value, onValueChange = { courseDuration.value = it }, placeholder = { Text("Enter course duration") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))
        TextField(value = courseDescription.value, onValueChange = { courseDescription.value = it }, placeholder = { Text("Enter course description") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            if (TextUtils.isEmpty(courseName.value) || TextUtils.isEmpty(courseDuration.value)) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                val id = UUID.randomUUID().toString()
                addDataToFirebase(id, courseName.value, courseDuration.value, courseDescription.value, context)
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Add Data")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = {
            context.startActivity(Intent(context, CourseDetailsActivity::class.java))
        }, modifier = Modifier.fillMaxWidth()) {
            Text("View Courses")
        }
    }
}

fun addDataToFirebase(id: String, name: String, duration: String, desc: String, context: Context) {
    val db = FirebaseFirestore.getInstance()
    val course = Course(id, name, duration, desc)

    db.collection("Courses").document(id).set(course)
        .addOnSuccessListener {
            Toast.makeText(context, "Success!", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Fail: $e", Toast.LENGTH_LONG).show()
        }
}