package com.sarah.features.onboarding.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit
) {
    val currentPage = viewModel.currentPage.collectAsState()
    val onboardingCompleted = viewModel.onboardingCompleted.collectAsState()
    val pagerState = rememberPagerState { viewModel.totalPages }
    
    LaunchedEffect(currentPage.value) {
        pagerState.animateScrollToPage(currentPage.value)
    }
    
    LaunchedEffect(onboardingCompleted.value) {
        if (onboardingCompleted.value) {
            onCompleted()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Skip Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = viewModel::completeOnboarding) {
                Text("Skip", color = MaterialTheme.colorScheme.primary)
            }
        }
        
        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            OnboardingPage(page = page, viewModel = viewModel)
        }
        
        // Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(viewModel.totalPages) { index ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            color = if (index == currentPage.value)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                )
                if (index < viewModel.totalPages - 1) {
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        }
        
        // Navigation Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = viewModel::previousPage,
                modifier = Modifier.weight(1f),
                enabled = currentPage.value > 0
            ) {
                Text("Back")
            }
            
            Button(
                onClick = {
                    if (currentPage.value < viewModel.totalPages - 1) {
                        viewModel.nextPage()
                    } else {
                        viewModel.completeOnboarding()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (currentPage.value == viewModel.totalPages - 1) "Done" else "Next")
            }
        }
    }
}

@Composable
fun OnboardingPage(page: Int, viewModel: OnboardingViewModel) {
    if (page < 0 || page >= viewModel.pages.size) return
    
    val pageData = viewModel.pages[page]
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = pageData.icon,
            fontSize = 80.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        Text(
            text = pageData.title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = pageData.description,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
