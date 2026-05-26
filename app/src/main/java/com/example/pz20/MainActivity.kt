package com.example.pz20

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    // Объявляем переменные для полей ввода
    private lateinit var nameInput: TextInputEditText
    private lateinit var surnameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var phoneInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var cityInput: TextInputEditText
    private lateinit var addButton: Button
    private lateinit var showButton: Button
    private lateinit var dataTextView: TextView

    // Переменная для базы данных Firebase
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация полей ввода
        nameInput = findViewById(R.id.nameInput)
        surnameInput = findViewById(R.id.surnameInput)
        emailInput = findViewById(R.id.emailInput)
        phoneInput = findViewById(R.id.phoneInput)
        ageInput = findViewById(R.id.ageInput)
        cityInput = findViewById(R.id.cityInput)
        addButton = findViewById(R.id.addButton)
        showButton = findViewById(R.id.showButton)
        dataTextView = findViewById(R.id.dataTextView)

        // Получаем ссылку на базу данных Firebase
        database = FirebaseDatabase.getInstance().getReference("Users")

        // Обработчик для кнопки "Добавить данные"
        addButton.setOnClickListener {
            addDataToDatabase()
        }

        // Обработчик для кнопки "Показать данные"
        showButton.setOnClickListener {
            loadDataFromDatabase()
        }
    }

    // Функция для добавления данных в базу данных
    private fun addDataToDatabase() {
        // Получаем данные из полей ввода
        val name = nameInput.text.toString().trim()
        val surname = surnameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val age = ageInput.text.toString().trim()
        val city = cityInput.text.toString().trim()

        // Проверяем, что все поля заполнены
        if (name.isEmpty() || surname.isEmpty() || email.isEmpty() ||
            phone.isEmpty() || age.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        // Создаем уникальный ID для записи
        val userId = database.push().key

        // Создаем объект User с данными
        val user = User(name, surname, email, phone, age.toIntOrNull() ?: 0, city)

        // Сохраняем данные в Firebase
        if (userId != null) {
            database.child(userId).setValue(user)
                .addOnSuccessListener {
                    Toast.makeText(this, "Данные успешно добавлены!", Toast.LENGTH_SHORT).show()
                    clearInputFields()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Ошибка при добавлении данных: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Функция для загрузки данных из базы данных
    private fun loadDataFromDatabase() {
        dataTextView.text = "Загрузка данных...\n"

        // Получаем данные из Firebase
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val stringBuilder = StringBuilder()
                stringBuilder.append("Данные из базы:\n\n")

                if (!snapshot.exists()) {
                    stringBuilder.append("Нет данных в базе")
                    dataTextView.text = stringBuilder.toString()
                    return
                }

                // Перебираем все записи
                for (userSnapshot in snapshot.children) {
                    val user = userSnapshot.getValue(User::class.java)
                    if (user != null) {
                        stringBuilder.append("ID: ${userSnapshot.key}\n")
                        stringBuilder.append("Имя: ${user.name}\n")
                        stringBuilder.append("Фамилия: ${user.surname}\n")
                        stringBuilder.append("Email: ${user.email}\n")
                        stringBuilder.append("Телефон: ${user.phone}\n")
                        stringBuilder.append("Возраст: ${user.age}\n")
                        stringBuilder.append("Город: ${user.city}\n")
                        stringBuilder.append("------------------------\n")
                    }
                }

                dataTextView.text = stringBuilder.toString()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Ошибка загрузки: ${error.message}", Toast.LENGTH_SHORT).show()
                dataTextView.text = "Ошибка при загрузке данных"
            }
        })
    }

    // Функция для очистки полей ввода
    private fun clearInputFields() {
        nameInput.text?.clear()
        surnameInput.text?.clear()
        emailInput.text?.clear()
        phoneInput.text?.clear()
        ageInput.text?.clear()
        cityInput.text?.clear()
    }
}