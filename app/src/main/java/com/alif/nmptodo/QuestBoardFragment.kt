package com.alif.nmptodo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.alif.nmptodo.databinding.FragmentQuestBoardBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class QuestBoardFragment : Fragment() {

    private var _binding: FragmentQuestBoardBinding? = null
    private val binding get() = _binding!!
    private var isCompleting = false
    private var quests: ArrayList<Quest> = ArrayList()
    private var iduser: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuestBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        iduser = (requireActivity() as MainActivity).iduser
        updateList()

        binding.fabAddQuest.setOnClickListener {
            val intent = Intent(requireContext(), AddQuestActivity::class.java)
            intent.putExtra("iduser",iduser)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadQuests()
        }
    }

    private fun loadQuests() {
        binding.progressQuests.visibility = View.VISIBLE
        binding.txtEmpty.visibility = View.GONE

        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "getQuests.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                val currentBinding = _binding ?: return@Listener
                Log.d("apiresult", it)
                currentBinding.progressQuests.visibility = View.GONE

                try {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Quest>>() { }.type
                        val parsedQuests: List<Quest> = Gson().fromJson(data.toString(), sType)
                        quests = ArrayList(parsedQuests)

                        updateList()
                        currentBinding.txtEmpty.visibility =
                            if (quests.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        quests.clear()
                        updateList()
                        currentBinding.txtEmpty.visibility = View.GONE
                        Snackbar.make(
                            currentBinding.root,
                            obj.optString("message", "Gagal mengambil Quest"),
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("QuestBoard", "Gagal membaca data Quest", e)
                    _binding?.let {
                        Snackbar.make(it.root, "Format data dari server tidak valid", Snackbar.LENGTH_LONG).show()
                    }
                }
            },
            Response.ErrorListener {
                val currentBinding = _binding ?: return@ErrorListener
                currentBinding.progressQuests.visibility = View.GONE
                Log.e("apiresult", it.message.toString())
                Snackbar.make(currentBinding.root, "Tidak bisa terhubung ke server", Snackbar.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvQuests) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = QuestAdapter(quests) { quest ->
                completeQuest(quest)
            }
        }
    }

    private fun completeQuest(quest: Quest) {
        if (isCompleting) return
        isCompleting = true
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "completeQuest.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                isCompleting = false
                val currentBinding = _binding ?: return@Listener
                Log.d("completeQuest", it)
                try {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "SUCCESS") {
                        val xp = obj.getInt("xp_gained")
                        val gold = obj.getInt("gold_gained")
                        Snackbar.make(
                            currentBinding.root,
                            "+$xp XP, +$gold Gold",
                            Snackbar.LENGTH_LONG
                        ).show()
                        loadQuests()
                    } else {
                        Snackbar.make(
                            currentBinding.root,
                            obj.optString("message", "Quest gagal diselesaikan"),
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("QuestBoard", "Gagal membaca respons Complete", e)
                    Snackbar.make(currentBinding.root, "Respons server tidak valid", Snackbar.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener {
                isCompleting = false
                val currentBinding = _binding ?: return@ErrorListener
                Log.e("completeQuest", it.message.toString())
                Snackbar.make(currentBinding.root, "Tidak bisa terhubung ke server", Snackbar.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["idquest"] = quest.id.toString()
                params["iduser"] = iduser.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
