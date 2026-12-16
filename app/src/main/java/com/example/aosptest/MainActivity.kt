package com.example.aosptest

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ListView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/**
 * Pure framework activity: android.app.Activity (NOT ComponentActivity),
 * android.widget.* only. No AndroidX / Material / Compose imports.
 */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            showStatus("Button pressed: Add (@android:drawable/ic_menu_add)")
        }
        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            showStatus("Button pressed: Search (@android:drawable/ic_menu_search)")
        }
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            showStatus("Button pressed: Delete (@android:drawable/ic_menu_delete)")
        }
        findViewById<Button>(R.id.btnHelp).setOnClickListener {
            showStatus("Button pressed: Help (@android:drawable/ic_menu_help)")
        }

        val editText = findViewById<EditText>(R.id.editText)
        editText.setOnEditorActionListener { _, _, _ ->
            showStatus("EditText: \"" + editText.text.toString() + "\"")
            false
        }

        findViewById<CheckBox>(R.id.checkBox).setOnCheckedChangeListener { _, checked ->
            showStatus("CheckBox checked = $checked")
        }

        findViewById<Switch>(R.id.switchControl).setOnCheckedChangeListener { _, checked ->
            showStatus("Switch checked = $checked")
        }

        findViewById<RadioGroup>(R.id.radioGroup).setOnCheckedChangeListener { _, checkedId ->
            val label = when (checkedId) {
                R.id.radioA -> "Radio A"
                R.id.radioB -> "Radio B"
                else -> "none"
            }
            showStatus("RadioGroup selected: $label")
        }

        val spinner = findViewById<Spinner>(R.id.spinner)
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("Alpha", "Beta", "Gamma")
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) {
                showStatus("Spinner selected: " + parent.getItemAtPosition(pos).toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                showStatus("Spinner: nothing selected")
            }
        }

        val listView = findViewById<ListView>(R.id.listView)
        val listItems = listOf(
            "simple_list_item_1 row 1",
            "simple_list_item_1 row 2",
            "simple_list_item_1 row 3",
            "simple_list_item_1 row 4",
            "simple_list_item_1 row 5"
        )
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listItems)
        listView.setOnItemClickListener { _, _, position, _ ->
            showStatus("ListView item: " + listItems[position])
        }

        findViewById<Button>(R.id.btnReadSettings).setOnClickListener {
            readSystemSettings()
        }

        findViewById<Button>(R.id.btnOpenSettings).setOnClickListener {
            // System firmware settings screen -- no custom UI.
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    /** Direct framework system-service / Settings reads, as required by the prompt. */
    private fun readSystemSettings() {
        val brightnessMode = Settings.System.getInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        )
        val brightness = Settings.System.getInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            -1
        )
        val airplane = Settings.Global.getInt(contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0)
        val appLabel = packageManager.getApplicationLabel(applicationInfo).toString()

        val text = "App: $appLabel\n" +
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Brightness mode: $brightnessMode, brightness: $brightness\n" +
            "Airplane mode (Settings.Global): $airplane"
        showStatus(text)
    }

    private fun showStatus(message: String) {
        status.text = "Status: $message"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
