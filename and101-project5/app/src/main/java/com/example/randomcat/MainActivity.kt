package com.example.randomcat

import PokemonAdapter
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import okhttp3.Headers
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager


class MainActivity : AppCompatActivity() {
    private lateinit var pokemonList: MutableList<Pokemon>
    private lateinit var rvPokemon: RecyclerView
    private lateinit var adapter: PokemonAdapter  // Make adapter a property

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvPokemon = findViewById(R.id.pet_list)
        pokemonList = mutableListOf()
        adapter = PokemonAdapter(pokemonList)
        rvPokemon.adapter = adapter
        rvPokemon.layoutManager = LinearLayoutManager(this)

        fetchPokemonList()
    }

    fun fetchPokemonList() {
        val client = AsyncHttpClient()
        val randomIds = (1..1010).shuffled().take(20)

        for (id in randomIds) {
            val url = "https://pokeapi.co/api/v2/pokemon/$id"

            client.get(url, object : JsonHttpResponseHandler() {
                override fun onSuccess(statusCode: Int, headers: Headers, json: JSON) {
                    val obj = json.jsonObject
                    val name = obj.getString("name").replaceFirstChar { it.uppercase() }
                    val typesArray = obj.getJSONArray("types")
                    val types = mutableListOf<String>()
                    for (i in 0 until typesArray.length()) {
                        val typeName = typesArray.getJSONObject(i)
                            .getJSONObject("type").getString("name")
                        types.add(typeName.replaceFirstChar { it.uppercase() })
                    }
                    val imageUrl = obj.getJSONObject("sprites").getString("front_default")

                    val pokemon = Pokemon(name, imageUrl, types.joinToString(", "))
                    runOnUiThread {
                        pokemonList.add(pokemon)
                        adapter.notifyItemInserted(pokemonList.size - 1)
                        Log.d("MainActivity", "Total Pokémon fetched so far: ${pokemonList.size}")
                    }

                }

                override fun onFailure(statusCode: Int, headers: Headers?, response: String, throwable: Throwable?) {
                    Log.e("PokeAPI", "Failed to fetch Pokémon $id: $response")
                }
            })
        }

    }

}
