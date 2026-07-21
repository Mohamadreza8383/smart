package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.VaultDatabase
import com.example.data.VaultRepository
import com.example.ui.VaultViewModel
import com.example.ui.VaultViewModelFactory
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : FragmentActivity() {
  private lateinit var database: VaultDatabase
  private lateinit var repository: VaultRepository
  private lateinit var factory: VaultViewModelFactory
  private var viewModelInstance: VaultViewModel? = null

  override fun onStop() {
    super.onStop()
    // Secure lock on app backgrounding (ignores screen rotation)
    if (!isChangingConfigurations) {
      val viewModel = viewModelInstance
      if (viewModel != null) {
        if (viewModel.isBiometricEnabled.value) {
          viewModel.lockWithBiometric()
        } else {
          viewModel.lockVault()
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModelInstance?.let { viewModel ->
      if (viewModel.isVaultUnlocked.value && viewModel.isBiometricLocked.value) {
        showBiometricPrompt()
      }
    }
  }

  private fun showBiometricPrompt() {
    val executor = ContextCompat.getMainExecutor(this)
    val biometricPrompt = BiometricPrompt(this, executor,
      object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          super.onAuthenticationSucceeded(result)
          viewModelInstance?.unlockWithBiometric()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          super.onAuthenticationError(errorCode, errString)
          Log.e("MainActivity", "Biometric error ($errorCode): $errString")
        }

        override fun onAuthenticationFailed() {
          super.onAuthenticationFailed()
        }
      })

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
      .setTitle("تأیید هویت صندوقچه")
      .setSubtitle("لطفا اثر انگشت خود را تأیید کنید")
      .setNegativeButtonText("لغو")
      .build()

    try {
      biometricPrompt.authenticate(promptInfo)
    } catch (e: Exception) {
      Log.e("MainActivity", "Biometric launch error: ${e.message}")
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room DB
    database = Room.databaseBuilder(
      applicationContext,
      VaultDatabase::class.java,
      "secure_vault_database"
    ).fallbackToDestructiveMigration().build()

    repository = VaultRepository(applicationContext, database.vaultDao())
    factory = VaultViewModelFactory(application, repository)

    setContent {
      MyApplicationTheme {
        val viewModel: VaultViewModel = viewModel(factory = factory)
        viewModelInstance = viewModel
        val isUnlocked by viewModel.isVaultUnlocked.collectAsState()

        LaunchedEffect(viewModel) {
          viewModel.biometricPromptTrigger.collectLatest { triggerTime ->
            if (triggerTime > 0L) {
              showBiometricPrompt()
            }
          }
        }

        Box(modifier = Modifier.fillMaxSize()) {
          if (isUnlocked) {
            VaultScreen(
              viewModel = viewModel,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            CalculatorScreen(
              viewModel = viewModel,
              modifier = Modifier.fillMaxSize()
            )
          }
        }
      }
    }
  }
}
