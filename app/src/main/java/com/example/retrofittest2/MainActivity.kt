package com.example.retrofittest2

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var nameEdt: EditText
    private lateinit var year: EditText
    private lateinit var price: EditText
    private lateinit var cpuModel: EditText
    private lateinit var hardDrive: EditText
    private lateinit var colorEdt: EditText
    private lateinit var postDataBtn: Button
    private lateinit var putDataBtn: Button
    private lateinit var deleteBtn: Button
    private lateinit var objectIdEdt: EditText
    private lateinit var responseTV: TextView
    private lateinit var loadingPB: ProgressBar

    // remember last created object id so user doesn't HAVE to type one
    private var lastCreatedId: String? = null
    private var lastPostedModel: Model? = null

    private val retrofitAPI by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.restful-api.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetrofitAPI::class.java)
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nameEdt = findViewById(R.id.idEdtName)
        year = findViewById(R.id.idYear)
        price = findViewById(R.id.idPrice)
        cpuModel = findViewById(R.id.idCpuModel)
        hardDrive = findViewById(R.id.idHardDrive)
        colorEdt = findViewById(R.id.idColor)
        postDataBtn = findViewById(R.id.idBtnPost)
        putDataBtn = findViewById(R.id.idBtnPut)
        deleteBtn = findViewById(R.id.idBtnDelete)
        objectIdEdt = findViewById(R.id.idEdtObjectId)
        responseTV = findViewById(R.id.idTVResponse)
        loadingPB = findViewById(R.id.idLoadingPB)

        // POST
        postDataBtn.setOnClickListener {
            val name = nameEdt.text.toString().trim()
            val yearVal = year.text.toString().trim()
            val priceVal = price.text.toString().trim()
            val cpu = cpuModel.text.toString().trim()
            val hdd = hardDrive.text.toString().trim()

            if (name.isBlank() || yearVal.isBlank() || priceVal.isBlank() || cpu.isBlank() || hdd.isBlank()) {
                Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val body = Model(
                name = name,
                data = Data(
                    year = yearVal,
                    price = priceVal,
                    cpu = cpu,
                    hdd = hdd,
                    color = null
                )
            )

            lastPostedModel = body
            postData(body)
        }

        // PUT (update color only, show updatedAt)
        putDataBtn.setOnClickListener {
            val colorValue = colorEdt.text.toString().trim()
            if (colorValue.isEmpty()) {
                Toast.makeText(this, "Enter a color to update", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val idToUpdate = lastCreatedId ?: "7" // fallback to sample id 7

            val bodyForPut = (lastPostedModel?.copy(
                data = lastPostedModel!!.data.copy(color = colorValue)
            )) ?: Model(
                name = nameEdt.text.toString(),
                data = Data(
                    year = year.text.toString(),
                    price = price.text.toString(),
                    cpu = cpuModel.text.toString(),
                    hdd = hardDrive.text.toString(),
                    color = colorValue
                )
            )

            putData(idToUpdate, bodyForPut)
        }

        // DELETE
        deleteBtn.setOnClickListener {
            val typedId = objectIdEdt.text.toString().trim()
            val idToDelete = when {
                typedId.isNotEmpty() -> typedId
                lastCreatedId != null -> lastCreatedId!!
                else -> {
                    Toast.makeText(this, "Enter an ID or create one first", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }
            deleteObject(idToDelete)
        }
    }

    private fun postData(item: Model) {
        loadingPB.visibility = View.VISIBLE
        responseTV.text = ""

        retrofitAPI.addObject(item).enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                loadingPB.visibility = View.GONE
                if (response.isSuccessful) {
                    val body = response.body()
                    lastCreatedId = body?.id
                    responseTV.text = buildString {
                        appendLine("Response Code: ${response.code()}")
                        appendLine("ID: ${body?.id}")
                        appendLine("Name: ${body?.name}")
                        appendLine("Created At: ${body?.createdAt}")
                    }
                } else {
                    responseTV.text = "Error ${response.code()}: ${response.errorBody()?.string()}"
                }
            }
            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                loadingPB.visibility = View.GONE
                responseTV.text = "Failure: ${t.message}"
            }
        })
    }

    private fun putData(id: String, item: Model) {
        loadingPB.visibility = View.VISIBLE
        responseTV.text = ""

        retrofitAPI.updateObject(id, item).enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                loadingPB.visibility = View.GONE
                if (response.isSuccessful) {
                    val body = response.body()
                    responseTV.text = buildString {
                        appendLine("Response Code: ${response.code()}")
                        appendLine("ID: ${body?.id}")
                        appendLine("Name: ${body?.name}")
                        appendLine("Updated At: ${body?.updatedAt}")
                        appendLine("Year: ${body?.data?.year}")
                        appendLine("Price: ${body?.data?.price}")
                        appendLine("CPU: ${body?.data?.cpuModel}")
                        appendLine("HDD: ${body?.data?.hardDiskSize}")
                        appendLine("Color: ${body?.data?.color}")
                    }
                } else {
                    responseTV.text = "Error ${response.code()}: ${response.errorBody()?.string()}"
                }
            }
            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                loadingPB.visibility = View.GONE
                responseTV.text = "Failure: ${t.message}"
            }
        })
    }

    private fun deleteObject(id: String) {
        loadingPB.visibility = View.VISIBLE
        responseTV.text = ""

        retrofitAPI.deleteObject(id).enqueue(object : Callback<DeleteResponce> {
            override fun onResponse(call: Call<DeleteResponce>, response: Response<DeleteResponce>) {
                loadingPB.visibility = View.GONE
                if (response.isSuccessful) {
                    val msg = response.body()?.message ?: "Deleted."
                    responseTV.text = buildString {
                        appendLine("Response Code: ${response.code()}")
                        appendLine(msg)
                    }
                } else {
                    responseTV.text = "Error ${response.code()}: ${response.errorBody()?.string()}"
                }
            }
            override fun onFailure(call: Call<DeleteResponce>, t: Throwable) {
                loadingPB.visibility = View.GONE
                responseTV.text = "Failure: ${t.message}"
            }
        })
    }
}