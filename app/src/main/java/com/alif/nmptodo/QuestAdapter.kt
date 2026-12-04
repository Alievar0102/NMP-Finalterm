package com.alif.nmptodo

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alif.nmptodo.databinding.CardQuestBinding
import android.content.Intent

class QuestAdapter(
    private val quests: ArrayList<Quest>,
    private val onCompleteClick: (Quest) -> Unit
) : RecyclerView.Adapter<QuestAdapter.QuestViewHolder>() {

    class QuestViewHolder(val binding: CardQuestBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestViewHolder {
        val binding = CardQuestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return QuestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestViewHolder, position: Int) {
        val quest = quests[position]

        with(holder.binding) {
            txtQuestName.text = quest.name

            val difficultyColor = when (quest.difficulty.lowercase()) {
                "easy" -> Color.parseColor("#2E9D62")
                "normal" -> Color.parseColor("#D99A20")
                "hard" -> Color.parseColor("#D64545")
                else -> Color.GRAY
            }
            chipDifficulty.text = quest.difficulty.uppercase()
            chipDifficulty.chipBackgroundColor = ColorStateList.valueOf(difficultyColor)
            chipDifficulty.setTextColor(Color.WHITE)

            when {
                quest.remaining > 0 -> {
                    txtRemaining.text = "${quest.remaining} hari lagi"
                    txtRemaining.setTextColor(Color.parseColor("#52606D"))
                }
                quest.remaining == 0 -> {
                    txtRemaining.text = "Hari ini!"
                    txtRemaining.setTextColor(Color.parseColor("#52606D"))
                }
                else -> {
                    txtRemaining.text = "Terlambat ${-quest.remaining} hari"
                    txtRemaining.setTextColor(Color.RED)
                }
            }

            if (quest.recurring == 1) {
                txtRecurring.visibility = View.VISIBLE
                txtRecurring.text = "🔁 Tiap ${quest.repeater ?: 1} hari"
            } else {
                txtRecurring.visibility = View.GONE
            }

            if (quest.detail.isNullOrBlank()) {
                txtQuestDetail.visibility = View.GONE
            } else {
                txtQuestDetail.visibility = View.VISIBLE
                txtQuestDetail.text = quest.detail
            }

            if (quest.remaining < 0) {
                cardQuest.strokeColor = Color.parseColor("#D64545")
                cardQuest.strokeWidth = (2 * root.resources.displayMetrics.density).toInt()
            } else {
                cardQuest.strokeColor = Color.parseColor("#E5E7EB")
                cardQuest.strokeWidth = (1 * root.resources.displayMetrics.density).toInt()
            }

            btnComplete.setOnClickListener {
                onCompleteClick(quest)
            }

            btnShare.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Aku sedang menjalankan quest \"${quest.name}\" (${quest.difficulty}) di Guild Quest!"
                )
                root.context.startActivity(Intent.createChooser(intent, "Bagikan quest lewat"))
            }
        }
    }

    override fun getItemCount(): Int {
        return quests.size
    }
}
