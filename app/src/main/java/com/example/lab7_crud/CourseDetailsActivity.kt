package com.example.lab7_crud
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
class CourseDetailsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    val context = LocalContext.current
                    val courseList = remember { mutableStateListOf<Course>() }

                    // Load data from Firebase
                    LaunchedEffect(Unit) {
                        val db = FirebaseFirestore.getInstance()

                        db.collection("Courses")
                            .get()
                            .addOnSuccessListener { result ->
                                if (!result.isEmpty) {
                                    for (doc in result.documents) {
                                        val course = doc.toObject(Course::class.java)
                                        course?.courseID = doc.id
                                        if (course != null) {
                                            courseList.add(course)
                                        }
                                    }
                                } else {
                                    Toast.makeText(
                                        context,
                                        "No data found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    context,
                                    "Fail to load data",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        "Course List",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            )
                        }
                    ) { padding ->

                        CourseListUI(
                            context = context,
                            courseList = courseList,
                            modifier = Modifier.padding(padding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CourseListUI(
    context: Context,
    courseList: SnapshotStateList<Course>,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        LazyColumn {
            items(courseList) { course ->

                Card(
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .clickable
                        {
                            val intent = Intent(context, UpdateCourseActivity::class.java)
                            intent.putExtra("courseID", course.courseID)
                            intent.putExtra("courseName", course.courseName)
                            intent.putExtra("courseDuration", course.courseDuration)
                            intent.putExtra("courseDescription", course.courseDescription)
                            context.startActivity(intent)
                        }
                ) {

                    Column(modifier = Modifier.padding(10.dp)) {

                        Text(
                            text = course.courseName ?: "",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CAF50)
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = course.courseDuration ?: "",
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = course.courseDescription ?: "",
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}