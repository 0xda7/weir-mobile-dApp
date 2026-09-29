package com.example.data.model

data class SecuritySettings(
    val requireBiometricsOrPin: Boolean = true,
    val antiPhishingPhrase: String = "WEIR-SOULBOUND-2026",
    val selectedNetwork: String = "Sui Mainnet",
    val rpcEndpoint: String = "https://fullnode.mainnet.sui.io:443",
    val autoLockTimeoutSeconds: Int = 180,
    val isAppLocked: Boolean = false
)
