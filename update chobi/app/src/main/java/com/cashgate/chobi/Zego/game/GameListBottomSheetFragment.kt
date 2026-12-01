package com.cashgate.chobi.Zego.game

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.Adapter.GameAdapter
import com.cashgate.chobi.addon.livestream.external.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.GetcodeResponse
import com.cashgate.chobi.utils.api.ApiClient.getClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.*
import net.lingala.zip4j.ZipFile
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class GameListBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnClose: ImageView
    private lateinit var game_container_loader: FrameLayout
    private var gameCode: String = ""

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.setOnShowListener {
            val bottomSheet =
                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)

            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isDraggable = false
            }
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.game_list_bottom_sheet, container, false)

        recyclerView = view.findViewById(R.id.recyclerVoiceEffects)
        game_container_loader = view.findViewById(R.id.progressLay)
        btnClose = view.findViewById(R.id.btnClose)

        btnClose.setOnClickListener { dismiss() }

        // ⭐ show loader while fetching game list
        game_container_loader.visibility = View.VISIBLE

        fetchGames()

        return view
    }

    override fun onStart() {
        super.onStart()

        dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    // ─────────────────────────────────────────────
    // Fetch Game List API
    // ─────────────────────────────────────────────

    private fun fetchGames() {

        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(requireContext(), R.string.connectivity_loss, Toast.LENGTH_SHORT).show()
            return
        }

        getClient(requireContext()).create(ApiInterface::class.java)
            .newGamesList()
            .enqueue(object : retrofit2.Callback<GameResponse> {

                override fun onResponse(
                    call: retrofit2.Call<GameResponse>,
                    response: retrofit2.Response<GameResponse>
                ) {

                    if (!response.isSuccessful || response.body() == null) {
                        Log.e("GameList", "Bad response")
                        return
                    }

                    val games = response.body()!!.data

                    // ⭐ hide loader after list loaded
                    game_container_loader.visibility = View.GONE

                    recyclerView.layoutManager = GridLayoutManager(context, 3)

                    recyclerView.adapter = GameAdapter(games) { game ->

                        val fm = parentFragmentManager

                      //  dismiss()

                        onGameClicked(
                            gameId = game.game_id.toString(),
                            downloadUrl = game.download_url,
                            fm = fm
                        )
                    }
                }

                override fun onFailure(call: retrofit2.Call<GameResponse>, t: Throwable) {
                    Log.e("GameList", "API failed: ${t.message}")
                }
            })
    }

    private fun getGameCode(onSuccess: (String) -> Unit) {

        getClient(requireContext()).create(ApiInterface::class.java)
            .getcodes(GetSet.getUserId())
            .enqueue(object : Callback<GetcodeResponse> {

                override fun onResponse(
                    call: Call<GetcodeResponse>,
                    response: Response<GetcodeResponse>
                ) {

                    if (response.isSuccessful && response.body() != null) {

                        val res = response.body()!!

                        if (res.status == "true") {

                            gameCode = res.code

                            Log.d("GameCode", "Code received: $gameCode")

                            onSuccess(gameCode)

                        } else {

                            Toast.makeText(
                                requireContext(),
                                "Code fetch failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<GetcodeResponse>, t: Throwable) {

                    Log.e("GameCode", "API error ${t.message}")
                }
            })
    }


    // ─────────────────────────────────────────────
    // Game Clicked
    // ─────────────────────────────────────────────

    private fun onGameClicked(
        gameId: String,
        downloadUrl: String,
        fm: FragmentManager
    ) {

        val gameFolder = File(
            requireContext().getExternalFilesDir(null),
            "BaishunGames/bs_$gameId"
        )

        val indexHtml = File(gameFolder, "web-mobile/index.html")

        Log.d("GameList", "gameId=$gameId")
        Log.d("GameList", "downloadUrl=$downloadUrl")

        // ⭐ Game already downloaded
        if (indexHtml.exists()) {

            Log.d("GameList", "Game cached")

            getGameCode { code ->
                openGame(indexHtml.absolutePath, fm, code , gameId)
            }

            return
        }

        game_container_loader.visibility = View.VISIBLE

        scope.launch {

            try {

                gameFolder.mkdirs()

                val zipFile = File(gameFolder, "game.zip")

                // ⭐ Download ZIP
                downloadZip(downloadUrl, zipFile)

                Log.d("GameList", "ZIP downloaded")

                // ⭐ Unzip
                ZipFile(zipFile).extractAll(gameFolder.absolutePath)

                Log.d("GameList", "ZIP extracted")

                zipFile.delete()

                // ⭐ Find index.html
                val htmlFile = gameFolder.walkTopDown()
                    .firstOrNull { it.name.equals("index.html", true) }

                withContext(Dispatchers.Main) {

                    game_container_loader.visibility = View.GONE

                    if (htmlFile != null) {

                        Log.d("GameList", "HTML found: ${htmlFile.absolutePath}")

                        getGameCode { code ->
                            openGame(htmlFile.absolutePath, fm, code , gameId)
                        }

                    } else {

                        Toast.makeText(
                            requireContext(),
                            "Game file missing",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                Log.e("GameList", "Download error ${e.message}")

                withContext(Dispatchers.Main) {

                    game_container_loader.visibility = View.GONE

                    Toast.makeText(
                        requireContext(),
                        "Download failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────
    // Open Game BottomSheet
    // ─────────────────────────────────────────────

    private fun openGame(indexHtmlPath: String, fm: FragmentManager, code: String , gameId : String) {

        BaishunGamesBottomSheet(
            indexHtmlPath,
            GetSet.getUserId(),
            code,
            "room_001",
            gameId
        ).show(fm, "BaishunGame")
    }

    // ─────────────────────────────────────────────
    // Download ZIP
    // ─────────────────────────────────────────────

    private suspend fun downloadZip(urlString: String, dest: File) {

        val url = URL(urlString)

        val conn = url.openConnection() as HttpURLConnection

        conn.connectTimeout = 20000
        conn.readTimeout = 120000
        conn.connect()

        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
            throw Exception("Server returned ${conn.responseCode}")
        }

        val totalSize = conn.contentLength

        conn.inputStream.use { input ->

            FileOutputStream(dest).use { output ->

                val buffer = ByteArray(8 * 1024)

                var downloaded = 0
                var read: Int

                while (input.read(buffer).also { read = it } != -1) {

                    output.write(buffer, 0, read)

                    downloaded += read

                    if (totalSize > 0) {

                        val progress = downloaded * 100 / totalSize

                        Log.d("GameDownload", "Progress $progress%")
                    }
                }
            }
        }
    }
}