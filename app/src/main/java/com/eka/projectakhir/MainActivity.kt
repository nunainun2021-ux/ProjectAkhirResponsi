package com.eka.projectakhir

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: TodoAdapter
    private val list = ArrayList<TodoModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDesc = findViewById<EditText>(R.id.etDesc)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnMaps = findViewById<Button>(R.id.btnMaps)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // FIREBASE
        dbRef = FirebaseDatabase.getInstance().getReference("todo")
        adapter = TodoAdapter(list, dbRef)
        recyclerView.adapter = adapter

        // ==========================
        // CREATE
        // ==========================
        btnAdd.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()

            if (title.isEmpty() || desc.isEmpty()) return@setOnClickListener

            val id = dbRef.push().key ?: return@setOnClickListener
            dbRef.child(id).setValue(TodoModel(id, title, desc, false))

            etTitle.text.clear()
            etDesc.text.clear()
        }

        // ==========================
        // MAPS
        // ==========================
        btnMaps.setOnClickListener {
            startActivity(Intent(this, MapsActivity::class.java))
        }

        // ==========================
        // READ
        // ==========================
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                for (data in snapshot.children) {
                    data.getValue(TodoModel::class.java)?.let {
                        list.add(it)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // ==========================
        // SWIPE DELETE (MERAH + ICON)
        // ==========================
        val swipeBackground = ColorDrawable(Color.RED)

        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
            ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.adapterPosition
                val todo = list[position]

                // DELETE FROM FIREBASE
                dbRef.child(todo.id).removeValue()
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val icon = ContextCompat.getDrawable(
                    this@MainActivity,
                    android.R.drawable.ic_menu_delete
                )

                // Background merah
                if (dX > 0) {
                    swipeBackground.setBounds(
                        itemView.left,
                        itemView.top,
                        itemView.left + dX.toInt(),
                        itemView.bottom
                    )
                } else if (dX < 0) {
                    swipeBackground.setBounds(
                        itemView.right + dX.toInt(),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )
                } else {
                    swipeBackground.setBounds(0, 0, 0, 0)
                }

                swipeBackground.draw(c)

                // Icon sampah
                icon?.let {
                    val margin = (itemView.height - it.intrinsicHeight) / 2
                    val top = itemView.top + margin
                    val bottom = top + it.intrinsicHeight

                    val left: Int
                    val right: Int

                    if (dX > 0) {
                        left = itemView.left + margin
                        right = left + it.intrinsicWidth
                    } else {
                        right = itemView.right - margin
                        left = right - it.intrinsicWidth
                    }

                    it.setBounds(left, top, right, bottom)
                    it.draw(c)
                }

                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }
        })

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
