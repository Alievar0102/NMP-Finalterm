package com.alif.nmptodo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.alif.nmptodo.databinding.FragmentProfileBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import org.json.JSONObject
import android.widget.AdapterView
import android.widget.ArrayAdapter

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    private val rankLetters = arrayOf("F", "E", "D", "C", "B", "A", "S")
    private val rankMinXp = arrayOf(0, 100, 300, 600, 1000, 1500, 2100)
    private val rankTitles = arrayOf(
        "Rekrut Baru", "Petualang", "Pemburu Quest", "Veteran Guild",
        "Elite Guild", "Pahlawan Negeri", "Legenda Hidup"
    )

    private val jobs = arrayOf("Newcomer", "Warrior", "Mage", "Archer", "Rogue")
    private var currentJob = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadSkinImage(1, binding.imgSkin1)
        loadSkinImage(2, binding.imgSkin2)

        binding.imgSkin1.setOnClickListener { changeSkin(1) }
        binding.imgSkin2.setOnClickListener { changeSkin(2) }
        binding.btnLogout.setOnClickListener { logout() }
        binding.spinnerJob.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, jobs
        )
        binding.spinnerJob.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (currentJob != "" && jobs[position] != currentJob) {
                    changeJob(jobs[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun getIdUser(): Int {
        return requireActivity().intent.getIntExtra("iduser", 0)
    }

    private fun loadProfile() {
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "getProfile.php"
        val iduser = getIdUser()

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener {
                Log.d("profile", it)
                if (activity != null) {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "SUCCESS") {
                        showProfile(obj.getJSONObject("data"))
                    }
                }
            },
            Response.ErrorListener {
                Log.e("profile", it.message.toString())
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

    private fun showProfile(data: JSONObject) {
        val username = data.getString("username")
        val rank = data.getString("rank").uppercase()
        val xp = data.getInt("xp")
        val gold = data.getInt("gold")
        val job = data.getString("job")
        val skin = data.getInt("skin")
        val penalty = data.getInt("penalty")

        with(binding) {
            txtUsername.text = username
            txtJob.text = "Kelas: $job"
            txtXp.text = "$xp XP"
            txtGold.text = "$gold Gold"
            txtRank.text = rank
            currentJob = job
            binding.spinnerJob.setSelection(jobs.indexOf(job).coerceAtLeast(0))
        }

        showRankProgress(rank, xp)
        loadSkinImage(skin, binding.imgCharacter)

        if (penalty > 0) {
            binding.txtPenalty.text =
                "Staff guild menurunkan XP-mu sebanyak $penalty karena tidak aktif"
            binding.txtPenalty.visibility = View.VISIBLE
        }
    }

    private fun showRankProgress(rank: String, xp: Int) {
        var idx = rankLetters.indexOf(rank)
        if (idx < 0) {
            idx = 0
        }
        binding.txtRankTitle.text = rankTitles[idx]

        if (idx == rankLetters.size - 1) {
            binding.progressRank.max = 100
            binding.progressRank.progress = 100
            binding.txtProgressLabel.text = "Puncak Guild telah kamu capai"
            binding.txtProgressDetail.text = "$xp XP · Namamu abadi di aula Guild"
        } else {
            val current = rankMinXp[idx]
            val next = rankMinXp[idx + 1]
            binding.progressRank.max = next - current

            var gained = xp - current
            if (gained < 0) {
                gained = 0
            }
            if (gained > next - current) {
                gained = next - current
            }
            binding.progressRank.progress = gained

            var remaining = next - xp
            if (remaining < 0) {
                remaining = 0
            }
            binding.txtProgressLabel.text = "Perjalanan menuju Rank ${rankLetters[idx + 1]}"
            binding.txtProgressDetail.text = "$xp / $next XP · $remaining XP lagi"
        }
    }

    private fun loadSkinImage(skin: Int, target: ImageView) {
        Picasso.get().load(Api.BASE_URL + "images/skin" + skin + ".png").into(target)
    }

    private fun changeSkin(skin: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "updateProfile.php"
        val iduser = getIdUser()

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener {
                Log.d("updateprofile", it)
                if (activity != null) {
                    loadProfile()
                }
            },
            Response.ErrorListener {
                Log.e("updateprofile", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                params["skin"] = skin.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun changeJob(job: String) {
        val q = Volley.newRequestQueue(requireContext())
        val url = Api.BASE_URL + "updateProfile.php"
        val iduser = getIdUser()

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener {
                Log.d("updateprofile", it)
                if (isAdded) {
                    loadProfile()
                }
            },
            Response.ErrorListener {
                Log.e("updateprofile", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["iduser"] = iduser.toString()
                params["job"] = job
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun logout() {
        startActivity(Intent(requireActivity(), LoginActivity::class.java))
        requireActivity().finish()
    }
}