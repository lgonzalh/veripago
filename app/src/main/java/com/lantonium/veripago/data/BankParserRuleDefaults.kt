package com.lantonium.veripago.data

object BankParserRuleDefaults {
    private const val amountPattern =
        """(?i)(?:te\s+enviaron|te\s+envi(?:ó|o)|recibiste|recibieron|transferencia\s+recibida|abono).*?\$?\s*([0-9][0-9.,]*)"""
    private const val namedSenderPattern =
        """(?i)(?:de|remitente)\s*[:\-]?\s*([\p{L}][\p{L} .'-]{2,60})"""
    private const val nequiSenderPattern =
        """(?i)(?:^|[·]\s*)([\p{L}][\p{L} .'-]{2,60}?)\s+te\s+envi(?:ó|o)"""

    fun builtInRules(now: Long = System.currentTimeMillis()): List<BankRuleEntity> = listOf(
        BankRuleEntity(
            ruleId = "builtin-nequi-sender",
            walletName = BankParserRuleConfig.NEQUI,
            androidPackage = BankParserRuleConfig.NEQUI_PACKAGE,
            amountRegex = amountPattern,
            senderRegex = nequiSenderPattern,
            isActive = true,
            updatedAt = now,
        ),
        BankRuleEntity(
            ruleId = "builtin-nequi-inbound",
            walletName = BankParserRuleConfig.NEQUI,
            androidPackage = BankParserRuleConfig.NEQUI_PACKAGE,
            amountRegex = amountPattern,
            senderRegex = namedSenderPattern,
            isActive = true,
            updatedAt = now,
        ),
        BankRuleEntity(
            ruleId = "builtin-daviplata-inbound",
            walletName = BankParserRuleConfig.DAVIPLATA,
            androidPackage = BankParserRuleConfig.DAVIPLATA_PACKAGE,
            amountRegex = amountPattern,
            senderRegex = namedSenderPattern,
            isActive = true,
            updatedAt = now,
        ),
    )

    fun mergeWithRemote(remoteRules: List<BankRuleEntity>): List<BankRuleEntity> =
        (builtInRules() + remoteRules).associateBy(BankRuleEntity::ruleId).values.toList()

    suspend fun ensureInstalled(database: VeriPagoDatabase) {
        val existingIds = database.bankRuleDao().getAll().mapTo(mutableSetOf(), BankRuleEntity::ruleId)
        val missing = builtInRules().filterNot { it.ruleId in existingIds }
        if (missing.isNotEmpty()) database.bankRuleDao().upsertAll(missing)
    }
}
