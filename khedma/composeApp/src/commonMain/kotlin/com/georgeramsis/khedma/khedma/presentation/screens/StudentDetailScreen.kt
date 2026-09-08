package com.georgeramsis.khedma.khedma.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.georgeramsis.khedma.khedma.presentation.viewmodel.LoadState
import com.georgeramsis.khedma.khedma.presentation.viewmodel.StudentDetailViewModel
import khedma.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailsScreen(
    studentId: String?, studentDetails: StudentDetailViewModel = koinViewModel(), onBack: () -> Unit
) {
    val currantStudent by studentDetails.student.collectAsState()
    val loadState by studentDetails.loadState.collectAsState()
    var currantMode by rememberSaveable { mutableStateOf(if (studentId == null) CurrantMode.Add else CurrantMode.View) }

    LaunchedEffect(studentId) {
        studentId?.let { studentDetails.loadStudentDetails(studentId = studentId) }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { /*Text("Student Details", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) */ },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (currantMode == CurrantMode.Add || currantMode == CurrantMode.Edit) {
                    IconButton(onClick = { currantMode = CurrantMode.View }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                } else {
                    IconButton(onClick = { currantMode = CurrantMode.Edit }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            })
    }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (currantMode == CurrantMode.Add) {
                LoadDetails(
                    studentDetails, currantMode = currantMode
                )
            } else {

                when (loadState) {
                    is LoadState.Error -> {
                        val message = (loadState as LoadState.Error).message
                        Text(message)
                    }

                    LoadState.Idle -> {
                        Text(
                            "Student Not Found",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.background(color = MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 10.dp)
                        )
                    }

                    LoadState.Loading -> {
                        // LoadHeader("Name", "")
                        CircularProgressIndicator()
                    }

                    LoadState.NotFound -> {
                        Text(
                            "Student Not Found",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.background(color = MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        LoadDetails(
                            studentDetails, currantMode = currantMode
                        )
                    }

                    LoadState.Success -> {

                        //------------------load Student Details--------------------------------------------

                        LoadDetails(
                            studentDetails, currantMode = currantMode
                        )

                    }
                }
            }
        }
    }
}

@Composable
fun LoadDetails(studentDetails: StudentDetailViewModel, currantMode: CurrantMode) {
    val currantStudent by studentDetails.student.collectAsState()
    val draft by studentDetails.draft.collectAsState()
    val selectedValue = if (currantMode == CurrantMode.View) {
        currantStudent
    } else {
        draft
    }
    val firstName = if (selectedValue?.firstName.isNullOrEmpty()) "" else selectedValue.firstName
    val lastName = if (selectedValue?.lastName.isNullOrEmpty()) "" else selectedValue.lastName
    val studentDetailsList: List<TransferData> = listOf(
        TransferData(
            Icons.Default.Phone, "${stringResource(Res.string.st_phone)}: ", selectedValue?.phone ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(phone = newValue)
            }
        }, TransferData(
            Icons.Default.MyLocation, "${stringResource(Res.string.st_address)}: ", selectedValue?.address ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(address = newValue)
            }
        }, TransferData(
            Icons.Default.CalendarMonth,
            "${stringResource(Res.string.st_birthdate)}: ",
            selectedValue?.dateOfBirth ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(dateOfBirth = newValue)
            }
        }, TransferData(
            Icons.Default.Email, "${stringResource(Res.string.st_email)}: ", selectedValue?.email ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(email = newValue)
            }
        }, TransferData(
            Icons.Default.Man4, "${stringResource(Res.string.class_title)}: ", selectedValue?.className ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(className = newValue)
            }
        }, TransferData(
            Icons.Default.School, "${stringResource(Res.string.stage_title)}: ", selectedValue?.stageName ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(stageName = newValue)
            }
        }, TransferData(
            Icons.Default.EditNote, "${stringResource(Res.string.st_notes)}: ", selectedValue?.notes ?: ""
        ) { newValue ->
            studentDetails.updateDraft { studentDetails ->
                studentDetails.copy(notes = newValue)
            }
        })
    LoadHeader(firstName, lastName, currantMode = currantMode, onFirstNameChange = { fname ->
        studentDetails.updateDraft { studentDetails ->
            studentDetails.copy(firstName = fname)
        }
    }, onLastNameChange = { lname ->
        studentDetails.updateDraft { studentDetails ->
            studentDetails.copy(lastName = lname)
        }
    })
    LazyColumn(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        items(studentDetailsList) { (icon, title, value, onValueChanged) ->
            StudentDetailCard(
                icon, title, value, cMode = currantMode, onValueChange = {
                    TextField(value = value, label = { Text(title) }, onValueChange = { newValue ->
                        onValueChanged(newValue)
                    })
                })
        }
    }

}

@Composable
fun LoadHeader(
    firstName: String,
    lastName: String,
    currantMode: CurrantMode,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit
) {
    if (currantMode == CurrantMode.Add || currantMode== CurrantMode.Edit) {
        Row(modifier = Modifier.fillMaxWidth().padding(17.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextField(
                value = firstName,
                label = { Text(stringResource(Res.string.st_fname)) },
                onValueChange = { newValue ->
                    onFirstNameChange(newValue)
                })
            TextField(
                value = lastName,
                label = { Text(stringResource(Res.string.st_lname)) },
                onValueChange = { newValue ->
                    onLastNameChange(newValue)
                })
        }

    } else {
        val color = getAvatarColor(firstName.hashCode())
        val firstLitter = firstName[0]
        Box(
            modifier = Modifier.size(150.dp).background(color = color, shape = RoundedCornerShape(100)),
            contentAlignment = Alignment.Center
        ) {

            Text(firstLitter.toString(), fontSize = 50.sp)
        }
        Spacer(Modifier.height(10.dp))


        Text("$firstName $lastName", fontSize = 24.sp)
    }
}

@Composable
fun StudentDetailCard(
    icon: ImageVector? = null,
    title: String,
    value: String,
    cMode: CurrantMode = CurrantMode.View,
    onValueChange: @Composable () -> Unit

) {

    ElevatedCard(
        modifier = Modifier.fillMaxWidth().padding(7.dp), shape = RoundedCornerShape(10)
    ) {

        Row(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            icon?.let { Icon(imageVector = it, contentDescription = title) }
            Spacer(Modifier.width(7.dp))
            Column {
                when (cMode) {
                    CurrantMode.View -> {
                        Text(title)
                        Text(value)
                    }

                    CurrantMode.Edit -> {
                        onValueChange()
                    }

                    CurrantMode.Add -> {
                        onValueChange()
                    }
                }

            }

        }
    }
}

fun getAvatarColor(colorNo: Int): Color {
    val avatarColors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFD32F2F), // Red
        Color(0xFF7B1FA2), // Purple
        Color(0xFFF57C00), // Orange
        Color(0xFF0097A7), // Teal
    )
    return avatarColors[abs(colorNo) % avatarColors.size]
}

enum class CurrantMode {
    Add, Edit, View
}

data class TransferData(
    val icon: ImageVector?, val title: String, val value: String, val onValueChange: (String) -> Unit
)