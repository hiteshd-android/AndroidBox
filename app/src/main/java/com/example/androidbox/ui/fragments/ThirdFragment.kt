package com.example.androidbox.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidbox.databinding.FragmentThirdBinding
import com.example.androidbox.ui.adapters.UserAdapter
import com.example.androidbox.viewmodels.UserViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ThirdFragment : Fragment() {
    lateinit var binding: FragmentThirdBinding

    private lateinit var viewModel: UserViewModel
    private lateinit var adapter: UserAdapter

    private var currentPage = 1
    private val limit = 10
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentThirdBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[UserViewModel::class.java]
        intiView()
        return binding.root
    }

    private fun intiView() {

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                adapter.filter(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        binding.btnNext.setOnClickListener {
            currentPage++
            viewModel.loadPosts(currentPage, limit)
            Log.e("TAG", "intiView: $currentPage")
        }

        binding.btnPre.setOnClickListener {
            if (currentPage > 1) {
                currentPage--
                viewModel.loadPosts(currentPage, limit)
                Log.e("TAG", "intiView:iiii  $currentPage")
            }
        }

        adapter = UserAdapter()
        binding.rvData.adapter = adapter
        binding.rvData.layoutManager = LinearLayoutManager(requireActivity())

        observeData()
        viewModel.loadPosts(currentPage, limit)

    }


    private fun observeData() {

        viewModel.posts.observe(requireActivity()) {
            adapter.addAll(ArrayList(it))
        }
    }

}