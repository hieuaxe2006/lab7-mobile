package com.example.lab7_crud
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.example.lab7_crud.Course
@OptIn(ExperimentalMaterial3Api::class)
class UpdateCourseActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val courseName = intent.getStringExtra("courseName")
        val courseDuration = intent.getStringExtra("courseDuration")
        val courseDescription = intent.getStringExtra("courseDescription")
        val courseID = intent.getStringExtra("courseID")

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text("Update Course")
                                }
                            )
                        }
                    ) { padding ->

                        UpdateUI(
                            context = LocalContext.current,
                            name = courseName,
                            duration = courseDuration,
                            description = courseDescription,
                            courseID = courseID,
                            modifier = Modifier.padding(padding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateUI(
    context: Context,
    name: String?,
    duration: String?,
    description: String?,
    courseID: String?,
    modifier: Modifier = Modifier
) {

    val courseName = remember { mutableStateOf(name ?: "") }
    val courseDuration = remember { mutableStateOf(duration ?: "") }
    val courseDescription = remember { mutableStateOf(description ?: "") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            placeholder = { Text("Enter course name") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(fontSize = 15.sp),
            singleLine = true
        )

        TextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            placeholder = { Text("Enter course duration") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(fontSize = 15.sp),
            singleLine = true
        )

        TextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            placeholder = { Text("Enter course description") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(fontSize = 15.sp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                if (TextUtils.isEmpty(courseName.value)) {
                    Toast.makeText(context, "Enter course name", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDuration.value)) {
                    Toast.makeText(context, "Enter course duration", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDescription.value)) {
                    Toast.makeText(context, "Enter course description", Toast.LENGTH_SHORT).show()
                } else {
                    updateDataToFirebase(
                        courseID,
                        courseName.value,
                        courseDuration.value,
                        courseDescription.value,
                        context
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Update Data")
        }
    }
}

// UPDATE FIREBASE
fun updateDataToFirebase(
    courseID: String?,
    name: String,
    duration: String,
    description: String,
    context: Context
) {

    val db = FirebaseFirestore.getInstance()

    val updatedCourse = Course(
        courseID,
        name,
        duration,
        description
    )

    if (courseID != null) {
        db.collection("Courses")
            .document(courseID)
            .set(updatedCourse)
            .addOnSuccessListener {
                Toast.makeText(context, "Course Updated", Toast.LENGTH_SHORT).show()
                context.startActivity(Intent(context, CourseDetailsActivity::class.java))
            }
            .addOnFailureListener {
                Toast.makeText(context, "Update Failed", Toast.LENGTH_SHORT).show()
            }
    }
}