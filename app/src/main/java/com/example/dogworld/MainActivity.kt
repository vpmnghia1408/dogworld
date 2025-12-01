package com.example.dogworld

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dogworld.ui.theme.DogworldTheme

data class Dog(val id: Int, val name: String, val breed: String, val image: Int)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DogworldTheme {
                DogWorldApp()
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DogWorldApp() {
    var screen by remember { mutableStateOf(0) } // 0: Column, 1: Row, 2: Main

    val dogImages = listOf(
        R.drawable.dog1, R.drawable.dog2, R.drawable.dog3, R.drawable.dog4, R.drawable.dog5
    )

    // tạo sẵn danh sách 20 chó
    val dogNames = listOf("Buddy", "Max", "Charlie", "Rocky", "Cooper", "Milo", "Luna", "Bella", "Duke", "Toby")
    val dogBreeds = listOf("Golden Retriever", "Labrador", "Poodle", "Bulldog", "Beagle", "Corgi", "Husky", "Dalmatian")

    val dogList = remember {
        mutableStateListOf<Dog>().apply {
            repeat(20) { index ->
                add(
                    Dog(
                        id = index + 1,
                        name = dogNames.random(),
                        breed = dogBreeds.random(),
                        image = dogImages.random()
                    )
                )
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("🐶 Dog World") }) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == 0,
                    onClick = { screen = 0 },
                    label = { Text("LazyColumn") },
                    icon = { Text("📜") }
                )
                NavigationBarItem(
                    selected = screen == 1,
                    onClick = { screen = 1 },
                    label = { Text("LazyRow") },
                    icon = { Text("➡️") }
                )
                NavigationBarItem(
                    selected = screen == 2,
                    onClick = { screen = 2 },
                    label = { Text("Main") },
                    icon = { Text("⚙️") }
                )
            }
        }
    ) { padding ->
        when (screen) {
            0 -> DogListColumn(dogList, Modifier.padding(padding))
            1 -> DogListRow(dogList, Modifier.padding(padding)) // ✅ truyền dogList xuống đây
            2 -> DogMainFeature(
                dogList = dogList,
                dogImages = dogImages,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

/**
 * LazyColumn hiển thị 20 con chó
 */
@Composable
fun DogListColumn(dogList: List<Dog>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(dogList) { dog ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Image(
                        painter = painterResource(dog.image),
                        contentDescription = dog.name,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(dog.name, fontWeight = FontWeight.Bold)
                        Text(dog.breed, color = Color.Gray)
                    }
                }
            }
        }
    }
}

/**
 * LazyRow đơn giản hiển thị ảnh chó
 */
@Composable
fun DogListRow(
    dogList: List<Dog>,              // nhận danh sách từ cha
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(dogList) { dog ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(140.dp)
                    .background(Color(0xFFE3F2FD))
                    .padding(8.dp)
            ) {
                // Ảnh chó
                Image(
                    painter = painterResource(dog.image),
                    contentDescription = dog.name,
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Tên chó
                Text(
                    text = dog.name,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Giống chó
                Text(
                    text = dog.breed,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize
                )
            }
        }
    }
}


/**
 * Phần main có vuốt xóa với icon thùng rác, và nút + để thêm random chó
 */
@Composable
fun DogMainFeature(
    dogList: MutableList<Dog>,
    dogImages: List<Int>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val id = (1..1000).random()
                    val names = listOf("Milo", "Luna", "Coco", "Duke", "Bella", "Toby", "Max", "Buddy")
                    val breeds = listOf("Corgi", "Pomeranian", "Husky", "Beagle", "Dalmatian", "Poodle")
                    val randomImg = dogImages.random()
                    dogList.add(Dog(id, names.random(), breeds.random(), randomImg))
                    Toast.makeText(context, "Added new dog!", Toast.LENGTH_SHORT).show()
                },
                containerColor = Color(0xFF81C784), // xanh lá nhẹ
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Dog",
                    tint = Color.White
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        modifier = modifier
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .background(Color(0xFFFDF8FF)), // nền nhẹ pastel
            state = listState
        ) {
            items(dogList, key = { it.id }) { dog ->
                DogItem(
                    dog = dog,
                    onClick = {
                        Toast.makeText(context, "Clicked ${dog.name}", Toast.LENGTH_SHORT).show()
                    },
                    onSwipeToDelete = {
                        dogList.remove(dog)
                        Toast.makeText(context, "${dog.name} removed", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

/**
 * Mỗi item có thể vuốt để xóa (hiện icon thùng rác đỏ bên trái)
 */
@Composable
fun DogItem(
    dog: Dog,
    onClick: () -> Unit,
    onSwipeToDelete: () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    val maxSwipe = 300f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (offsetX > 200f) onSwipeToDelete()
                        offsetX = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        offsetX = (offsetX + dragAmount).coerceIn(0f, maxSwipe)
                    }
                )
            }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        // Nền đỏ + icon thùng rác
        if (offsetX > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFF5252)),
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .size(36.dp)
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = offsetX.dp)
                .clickable { onClick() },
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(dog.image),
                    contentDescription = dog.name,
                    modifier = Modifier.size(60.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(dog.name, fontWeight = FontWeight.Bold)
                    Text(dog.breed, color = Color.Gray)
                }
                Text("🐾")
            }
        }
    }
}
