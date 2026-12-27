package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PhotoWithViews(imageUrl: String, modifier: Modifier) {
    var views by remember(imageUrl) { mutableStateOf<Long?>(null) }
    LaunchedEffect(imageUrl) {
        FirebaseFirestore.getInstance().collection("jobs").whereEqualTo("imageUrl", imageUrl).limit(1).get()
            .addOnSuccessListener { q ->
                q.documents.firstOrNull()?.reference?.collection("views")?.count()
                    ?.get(AggregateSource.SERVER)?.addOnSuccessListener { views = it.count }
            }
    }
    Box(modifier) {
        coil.compose.AsyncImage(model = imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        views?.let { n ->
            Row(Modifier.align(Alignment.BottomStart).padding(4.dp).background(Color(0x99000000), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(12.dp, 8.dp)) {
                    drawOval(Color.White, Offset.Zero, Size(size.width, size.height), style = Stroke(1.dp.toPx()))
                    drawCircle(Color.White, size.height / 4)
                }
                Spacer(Modifier.width(4.dp))
                Text(n.toString(), color = Color.White, fontSize = 10.sp)
            }
        }
    }
}
