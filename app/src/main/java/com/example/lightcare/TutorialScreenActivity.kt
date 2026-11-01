package com.example.lightcare
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.lightcare.Tutorial.FragmentTutorial1
import com.example.lightcare.Tutorial.FragmentTutorial2
import com.example.lightcare.Tutorial.FragmentTutorial3
import com.example.lightcare.Tutorial.TutorialFragmentAdapter
import com.example.lightcare.databinding.ActivityTutorialScreenBinding

class TutorialScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTutorialScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragmentsList = listOf(
            FragmentTutorial1(),
            FragmentTutorial2(),
            FragmentTutorial3()
        )

        val adapter = TutorialFragmentAdapter(this, fragmentsList)

        binding.tutorialMessageViewPager.adapter = adapter

        binding.dotIndicator.attachTo(binding.tutorialMessageViewPager)
    }
}
