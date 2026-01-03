package com.eka.projectakhir

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference

class TodoAdapter(
    private val list: ArrayList<TodoModel>,
    private val dbRef: DatabaseReference
) : RecyclerView.Adapter<TodoAdapter.ViewHolder>() {

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val desc: TextView = v.findViewById(R.id.tvDesc)
        val check: CheckBox = v.findViewById(R.id.checkDone)
        val container: LinearLayout = v.findViewById(R.id.cardContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(h: ViewHolder, position: Int) {
        val todo = list[position]

        h.title.text = todo.title
        h.desc.text = todo.desc

        h.check.setOnCheckedChangeListener(null)
        h.check.isChecked = todo.done

        if (todo.done) {
            h.container.setBackgroundColor(Color.parseColor("#EEEEEE"))
            h.title.paintFlags = h.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            h.container.setBackgroundColor(Color.WHITE)
            h.title.paintFlags = h.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // UPDATE DONE
        h.check.setOnCheckedChangeListener { _, isChecked ->
            dbRef.child(todo.id).child("done").setValue(isChecked)
        }

        // UPDATE EDIT
        h.container.setOnClickListener {
            showEditDialog(h.container.context, todo)
        }

        // DELETE
        h.container.setOnLongClickListener {
            dbRef.child(todo.id).removeValue()
            true
        }
    }

    override fun getItemCount(): Int = list.size

    private fun showEditDialog(context: Context, todo: TodoModel) {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 0)
        }

        val etTitle = android.widget.EditText(context).apply {
            setText(todo.title)
        }
        val etDesc = android.widget.EditText(context).apply {
            setText(todo.desc)
        }

        layout.addView(etTitle)
        layout.addView(etDesc)

        AlertDialog.Builder(context)
            .setTitle("Edit Todo")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                dbRef.child(todo.id).child("title").setValue(etTitle.text.toString())
                dbRef.child(todo.id).child("desc").setValue(etDesc.text.toString())
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
