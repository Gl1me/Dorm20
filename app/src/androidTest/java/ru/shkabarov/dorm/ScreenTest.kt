package ru.shkabarov.dorm

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*

class ScreenTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    private fun tap(text:String)=ui.onAllNodesWithText(text)[0].performClick()
    private fun type(label:String,value:String)=ui.onNodeWithText(label).performTextInput(value)
    private fun see(text:String){
        ui.waitUntil(5000){ui.onAllNodesWithText(text,substring=true).fetchSemanticsNodes().isNotEmpty()}
    }
    private val unique=System.nanoTime().toString().takeLast(8)
    @Test fun room(){
        tap("Комнаты")
        tap("Добавить комнату")
        type("Номер",unique)
        type("Вместимость","2")
        tap("Сохранить")
        see(unique+"  •")
    }
    private fun addStudent(){
        tap("Студенты")
        tap("Добавить студента")
        type("Номер билета",unique)
        type("ФИО","Орлов "+unique)
        type("Группа","24ит17")
        tap("Сохранить")
        see(unique+"  •")
    }
    @Test fun student(){ addStudent() }
    @Test fun search(){
        addStudent()
        type("ФИО или номер билета",unique)
        ui.onNodeWithText("Орлов "+unique,substring=true).assertExists()
    }
    @Test fun edit(){
        addStudent()
        ui.onNodeWithText("Орлов "+unique,substring=true).performScrollTo().performClick()
        tap("Изменить данные")
        ui.onNodeWithText("24ит17").performTextReplacement("25ИТ")
        tap("Сохранить")
        see(unique+"  •  25ИТ")
    }
    @Test fun remove(){
        addStudent()
        ui.onNodeWithText("Орлов "+unique,substring=true).performScrollTo().performClick()
        tap("Удалить карточку")
        tap("Удалить")
        see("Добавить студента")
        ui.onAllNodesWithText(unique,substring=true).assertCountEquals(0)
    }
}
