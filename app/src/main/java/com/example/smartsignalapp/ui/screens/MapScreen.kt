package com.example.smartsignalapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsignalapp.model.CellSignalModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*
import kotlinx.coroutines.tasks.await

@Composable
fun MapScreen(
    currentSignal: CellSignalModel = CellSignalModel("Unknown", "No Signal", -1, -1),
    onNavigateBack: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Initial location (e.g., Paris)
    val initialLocation = LatLng(48.8566, 2.3522)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLocation, 15f)
    }

    // Effect to update camera to real location on start
    LaunchedEffect(Unit) {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val location = fusedLocationClient.lastLocation.await()
            if (location != null) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                    LatLng(location.latitude, location.longitude),
                    15f
                )
            }
        } catch (e: SecurityException) {
            // Permission not granted handled in MainActivity
        } catch (e: Exception) {
            // Handle other errors
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar with Title and Signal Strength
        TopBarWithSignal(currentSignal, onNavigateBack)
        
        // Search Bar
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it }
        )
        
        // Filter Chips
        FilterChipsRow(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )
        
        // Real Google Map
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = true, // Requires permissions already granted in MainActivity
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = true,
                    zoomControlsEnabled = false
                )
            ) {
                // We can add markers here later based on signal data
                Marker(
                    state = MarkerState(position = cameraPositionState.position.target),
                    title = "Current Signal",
                    snippet = "${currentSignal.signalDbm} dBm (${currentSignal.networkType})"
                )
            }
        }
        
        // Signal Quality Legend
        SignalLegend()
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun TopBarWithSignal(signal: CellSignalModel, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "SmartSignal Map",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = signal.operator,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val signalColor = if (signal.signalDbm > -80) Color(0xFF4CAF50) else Color(0xFFFBBC04)
                    Text(
                        text = "${signal.signalDbm}dBm",
                        fontSize = 12.sp,
                        color = signalColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        IconButton(onClick = { }) {
            Icon(Icons.Default.Menu, contentDescription = "Menu")
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { 
            Text("Search for 'Best Signal' locations")
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedBorderColor = Color(0xFF4285F4)
        ),
        singleLine = true
    )
}

@Composable
fun FilterChipsRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    val filters = listOf("5G Only", "4G LTE", "High Speed")
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { filter ->
            val isSelected = filter == selectedFilter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(if (isSelected) "All" else filter) },
                label = { 
                    Text(
                        filter,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF4285F4),
                    selectedLabelColor = Color.White,
                    containerColor = Color(0xFFF0F0F0),
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null
            )
        }
    }
}

@Composable
fun MapArea() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.5f)
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE8F0FE))
    ) {
        // Mock Map Content
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mock map grid lines
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Mock Signal Markers
                SignalMarker(
                    modifier = Modifier.align(Alignment.TopStart),
                    signalStrength = -75,
                    networkType = "4G"
                )
                
                SignalMarker(
                    modifier = Modifier.align(Alignment.TopCenter),
                    signalStrength = -85,
                    networkType = "5G"
                )
                
                SignalMarker(
                    modifier = Modifier.align(Alignment.Center),
                    signalStrength = -70,
                    networkType = "5G"
                )
                
                SignalMarker(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    signalStrength = -90,
                    networkType = "4G"
                )
                
                SignalMarker(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    signalStrength = -65,
                    networkType = "5G"
                )
                
                // Center location button
                FloatingActionButton(
                    onClick = { },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    containerColor = Color(0xFF4285F4),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = "My Location",
                        tint = Color.White
                    )
                }
            }
        }
        
        // Map overlay with location names
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Golden Gate Bridge",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Text(
                text = "San Francisco",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Text(
                text = "Cow Palace Arena",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun SignalMarker(
    modifier: Modifier = Modifier,
    signalStrength: Int,
    networkType: String
) {
    val color = when {
        signalStrength >= -70 -> Color(0xFF4CAF50) // Excellent - Green
        signalStrength >= -80 -> Color(0xFFFBBC04) // Fair - Yellow
        signalStrength >= -90 -> Color(0xFFEA4335) // Poor - Orange/Red
        else -> Color(0xFF9E9E9E) // Very Poor - Gray
    }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = networkType,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = "${signalStrength}dBm",
                        fontSize = 8.sp,
                        color = color
                    )
                }
            }
        }
        
        // Pin indicator
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
    }
}

@Composable
fun SignalLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Signal bars legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SignalLegendItem(color = Color(0xFF4CAF50), label = "Excellent", range = "-50 to -70")
            SignalLegendItem(color = Color(0xFFFBBC04), label = "Fair", range = "-71 to -85")
            SignalLegendItem(color = Color(0xFFEA4335), label = "Poor", range = "-86 to -100")
        }
    }
}

@Composable
fun SignalLegendItem(color: Color, label: String, range: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = range,
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MapBottomNavigationBar() {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Map, contentDescription = null) },
            label = { Text("Map") },
            selected = true,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
            label = { Text("Signal Test") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Settings") },
            selected = false,
            onClick = { }
        )
    }
}
