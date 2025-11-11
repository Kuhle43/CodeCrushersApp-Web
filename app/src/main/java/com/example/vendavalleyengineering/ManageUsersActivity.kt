package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageUsersActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    // FIX A: Change list type to UserModel
    private val userList = mutableListOf<UserModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_users)

        // 1. Initialize Views
        recyclerView = findViewById(R.id.users_recycler_view)
        val backButton: Button = findViewById(R.id.button_back_to_dashboard)

        // 2. Setup RecyclerView and Adapter
        // FIX B: Cast the list to ArrayList<UserModel>
        userAdapter = UserAdapter(
            userList as ArrayList<UserModel>,
            onEditRole = ::handleEditRoleClick,
            onToggleStatus = ::handleToggleStatusClick
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = userAdapter

        // 3. Setup Listeners
        backButton.setOnClickListener {
            finish()
        }

        // 4. Load Data
        fetchUserList()
    }

    override fun onResume() {
        super.onResume()
        // Clear and reload list to ensure current status is displayed
        userList.clear()
        fetchUserList()
    }

    private fun fetchUserList() {
        if (userList.isNotEmpty()) {
            userList.clear()
        }

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No user accounts found.", Toast.LENGTH_SHORT).show()
                    userAdapter.notifyDataSetChanged()
                    return@addOnSuccessListener
                }

                for (document in result) {
                    // FIX C: Use UserModel and map fields correctly
                    val user = UserModel(
                        uid = document.id, // Map document ID to UserModel's uid
                        name = document.getString("name") ?: "N/A",
                        email = document.getString("email") ?: "N/A",
                        role = document.getString("role") ?: "customer",
                        // Map the Firestore field to the UserModel's is_active field
                        is_active = document.getBoolean("is_active") ?: true
                    )
                    userList.add(user)
                }
                userAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading user list: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // --- Button Click Handlers ---

    private fun handleEditRoleClick(user: UserModel) {
        Toast.makeText(this, "Editing role for ${user.name} (${user.email}).", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, EditUserRoleActivity::class.java).apply {
            // Use user.uid
            putExtra("USER_ID", user.uid)
            putExtra("CURRENT_ROLE", user.role)
            putExtra("USER_NAME", user.name)
        }
        startActivity(intent)
    }

    private fun handleToggleStatusClick(user: UserModel) {
        val newStatus = !user.is_active // Use is_active from UserModel

        Toast.makeText(this, "Toggling status for ${user.name} (${user.email}) to $newStatus.", Toast.LENGTH_SHORT).show()

        db.collection("users").document(user.uid) // Use user.uid
            .update("is_active", newStatus) // Use Firestore field "is_active"
            .addOnSuccessListener {
                Toast.makeText(this, "${user.name} status updated successfully.", Toast.LENGTH_SHORT).show()
                // Refresh the list to reflect the change immediately
                userList.clear()
                fetchUserList()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to update status: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}