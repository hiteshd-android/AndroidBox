package com.example.androidbox.ui.fragments

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.databinding.FragmentHomeBinding
import com.example.androidbox.interfaces.OnClickHandler
import com.example.androidbox.ui.activities.AdsActivity
import com.example.androidbox.ui.activities.FileManagerActivity
import com.example.androidbox.ui.activities.MatrixGameActivity
import com.example.androidbox.ui.activities.RecyclerMatrixGameActivity
import com.example.androidbox.ui.adapters.UserAdapter
import com.example.androidbox.utils.Common
import com.example.androidbox.viewmodels.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment(), OnClickHandler {
    private lateinit var binding: FragmentHomeBinding
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var userAdapter: UserAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        intView()
        return binding.root
    }

    private fun intView() {
        binding.clickHandler = this
        viewModel.loadUsers()

        Common.show(requireActivity())

        layoutManager = LinearLayoutManager(requireActivity())
        userAdapter = UserAdapter()
        binding.rvUserList.layoutManager = layoutManager
        binding.rvUserList.adapter = userAdapter

        binding.rvUserList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(
                recyclerView: RecyclerView,
                dx: Int,
                dy: Int
            ) {
                super.onScrolled(recyclerView, dx, dy)
                if (!recyclerView.canScrollVertically(1)) {
                    viewModel.loadUsers()
                }
            }
        })

        viewModel.users.observe(requireActivity()) { userList ->
            userAdapter.addAll(userList)
            Common.hide()
        }

        viewModel.isLoadingData.observe(requireActivity()) { isLoading ->
            binding.pbUser.isVisible = isLoading
        }


    }


    override fun view(view: View) {
        when (view.id) {
            binding.btnFileManager.id -> {

                if (hasStoragePermission()) {

                    if (!Environment.isExternalStorageManager()) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                        )
                        startActivity(intent)
                    } else {
                        requireActivity().startActivity(
                            Intent(
                                requireActivity(),
                                FileManagerActivity::class.java
                            )
                        )
                    }


                } else {
                    requestPermissions(requireActivity())
                    Toast.makeText(requireActivity(), "Please allow Permission", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.btnAds.id -> {
                requireActivity().startActivity(Intent(requireActivity(), AdsActivity::class.java))
            }

            binding.btnGame.id -> {
                requireActivity().startActivity(
                    Intent(
                        requireActivity(),
                        MatrixGameActivity::class.java
                    )
                )
            }

            binding.btnRecyclerMatrix.id -> {
                requireActivity().startActivity(
                    Intent(
                        requireActivity(),
                        RecyclerMatrixGameActivity::class.java
                    )
                )
            }
        }

    }


    fun hasStoragePermission(): Boolean {

        return if (Build.VERSION.SDK_INT >= 33) {

            ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED &&

                    ContextCompat.checkSelfPermission(
                        requireActivity(),
                        Manifest.permission.READ_MEDIA_VIDEO
                    ) == PackageManager.PERMISSION_GRANTED &&

                    ContextCompat.checkSelfPermission(
                        requireActivity(),
                        Manifest.permission.READ_MEDIA_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED

        } else {
            ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }


    fun requestPermissions(activity: Activity) {

        if (Build.VERSION.SDK_INT >= 33) {
            activity.requestPermissions(
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ),
                100
            )

        } else {
            activity.requestPermissions(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ),
                100
            )
        }
    }

}