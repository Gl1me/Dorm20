package ru.shkabarov.dorm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF00645D),
                background=Color(0xFFF1F4F6),onBackground=Color(0xFF142D47),
                surface=Color.White,secondaryContainer=Color(0xFF9CE6D1))){
                DormApp()
            }
        }
    }
}

@Composable fun DormApp(vm:StayViewModel=viewModel()){
    val data by vm.records.collectAsState()
    val nav=rememberNavController()
    val current=nav.currentBackStackEntryAsState().value?.destination?.route
    val tabs=listOf("rooms" to androidx.compose.ui.res.stringResource(R.string.text_1),"students" to androidx.compose.ui.res.stringResource(R.string.text_14),"payments" to androidx.compose.ui.res.stringResource(R.string.text_59),"debts" to androidx.compose.ui.res.stringResource(R.string.text_60))
    val host=remember { SnackbarHostState() }
    LaunchedEffect(vm.message){
        if(vm.message.isNotEmpty()){
            val m=vm.message
            vm.message=""
            android.widget.Toast.makeText(vm.getApplication<android.app.Application>(),m,android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    fun open(route:String){ nav.navigate(route){ popUpTo("home");launchSingleTop=true } }
    Scaffold(snackbarHost={ SnackbarHost(host) },bottomBar={
        NavigationBar(containerColor=Color.White){
            tabs.forEach { (route,name)->
                NavigationBarItem(current==route,{open(route)},icon={Text(name,style=MaterialTheme.typography.labelLarge)})
            }
        }
    }) { padding->
        NavHost(nav,"home",Modifier.padding(padding)){
            composable("home"){ Page(androidx.compose.ui.res.stringResource(R.string.app_name)){
                Metric(androidx.compose.ui.res.stringResource(R.string.text_61),data.rooms.sumOf { data.free(it) }.toString())
                tabs.forEach { (route,name)->Entry(if(route=="payments") androidx.compose.ui.res.stringResource(R.string.text_62) else if(route=="debts") androidx.compose.ui.res.stringResource(R.string.text_63) else name){open(route)} }
            }}
            composable("rooms"){ Rooms(data,vm){nav.navigate("room/"+it)} }
            composable("room/{id}"){ entry->RoomCard(data,vm,entry.arguments?.getString("id")!!.toLong()){nav.navigate("student/"+it)} }
            composable("students"){ Students(data,vm){nav.navigate("student/"+it)} }
            composable("student/{id}"){ entry->StudentCard(data,vm,entry.arguments?.getString("id")!!.toLong()) }
            composable("payments"){ Payments(data,vm) }
            composable("debts"){ Debts(data,vm){nav.navigate("student/"+it)} }
        }
    }
    if(vm.form.isNotEmpty()) Forms(vm,data){nav.popBackStack()}
}

@Composable fun Page(title:String,content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text(title,style=MaterialTheme.typography.headlineMedium)
        content()
    }
}
@Composable fun Metric(title:String,value:String){
    Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF142D47)),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(20.dp)){
            Text(title,color=Color.White)
            Text(value,color=Color(0xFF9CE6D1),style=MaterialTheme.typography.headlineMedium)
        }
    }
}
@Composable fun Entry(label:String,action:()->Unit){
    Card(onClick=action,modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White)){
        Text(label,Modifier.padding(18.dp))
    }
}
@Composable fun Action(label:String,action:()->Unit){
    Button(action,Modifier.fillMaxWidth().heightIn(min=52.dp)){ Text(label) }
}
@Composable fun Field(label:String,value:String,change:(String)->Unit){
    OutlinedTextField(value,change,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true)
}
