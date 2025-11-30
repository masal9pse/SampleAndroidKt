package com.example.sampleandroidkt

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.URL
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 初回時にAPIを実行
        lifecycleScope.launch {
            val result = getAPI()
            // デバッガーで result の値を確認できます
            val t = 3;
        }
    }

    private suspend fun getAPI(): String = withContext(Dispatchers.IO) {
        var urlConnection: HttpURLConnection? = null
        var inputStream: InputStream? = null
        var result = ""
        var str = ""

        try {
            val url = URL("https://httpbin.org/ip")
            // 接続先URLへのコネクションを開く．まだ接続されていない
            urlConnection = url.openConnection() as HttpURLConnection
            // 接続タイムアウトを設定
            urlConnection.connectTimeout = 10000
            // レスポンスデータの読み取りタイムアウトを設定
            urlConnection.readTimeout = 10000
            // ヘッダーにUser-Agentを設定
            urlConnection.addRequestProperty("User-Agent", "Android")
            // ヘッダーにAccept-Languageを設定
            urlConnection.addRequestProperty("Accept-Language", Locale.getDefault().toString())
            // HTTPメソッドを指定
            urlConnection.requestMethod = "GET"
            //リクエストボディの送信を許可しない
            urlConnection.doOutput = false
            //レスポンスボディの受信を許可する
            urlConnection.doInput = true
            // 通信開始
            urlConnection.connect()
            // レスポンスコードを取得
            val statusCode = urlConnection.responseCode
            // レスポンスコード200は通信に成功したことを表す
            if (statusCode == 200) {
                inputStream = urlConnection.inputStream
                val bufferedReader = BufferedReader(InputStreamReader(inputStream, "utf-8"))
                // 1行ずつレスポンス結果を取得しstrに追記
                result = bufferedReader.readLine()
                while (result != null) {
                    str += result
                    result = bufferedReader.readLine()
                }
                bufferedReader.close()
            }
        } catch (e: MalformedURLException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            try {
                inputStream?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            try {
                urlConnection?.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // レスポンス結果のJSONをString型で返す
        str
    }
}