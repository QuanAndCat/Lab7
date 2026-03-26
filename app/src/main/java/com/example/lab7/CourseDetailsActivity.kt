package com.example.lab7

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val courseList = remember { mutableStateListOf<Course>() }

                LaunchedEffect(Unit) {
                    FirebaseFirestore.getInstance().collection("Courses").get()
                        .addOnSuccessListener { result ->
                            for (doc in result.documents) {
                                val c = doc.toObject(Course::class.java)
                                if (c != null) {
                                    c.courseID = doc.id
                                    courseList.add(c)
                                }
                            }
                        }
                }

                Scaffold(
                    topBar = { TopAppBar(title = { Text("Course List") }) }
                ) { padding ->
                    LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
                        items(courseList) { course ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(8.dp).clickable {
                                    val intent = Intent(context, UpdateCourseActivity::class.java).apply {
                                        putExtra("courseID", course.courseID)
                                        putExtra("courseName", course.courseName)
                                        putExtra("courseDuration", course.courseDuration)
                                        putExtra("courseDescription", course.courseDescription)
                                    }
                                    context.startActivity(intent)
                                },
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = course.courseName ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                                    Text(text = "Duration: ${course.courseDuration}")
                                    Text(text = "Desc: ${course.courseDescription}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}