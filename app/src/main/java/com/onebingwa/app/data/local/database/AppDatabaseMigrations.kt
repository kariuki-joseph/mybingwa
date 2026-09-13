package com.onebingwa.app.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offers_new` (
                `id` BLOB NOT NULL,
                `groupId` TEXT NOT NULL DEFAULT '',
                `name` TEXT NOT NULL,
                `ussdCode` TEXT NOT NULL,
                `price` INTEGER NOT NULL,
                `type` TEXT NOT NULL DEFAULT 'VOICE',
                `tag` TEXT,
                `isActive` INTEGER NOT NULL DEFAULT 1,
                `isVerified` INTEGER NOT NULL DEFAULT 0,
                `autoReschedule` INTEGER DEFAULT 0,
                `autoRescheduleRunTime` TEXT DEFAULT '00:01',
                `autoRetryConnectionProblems` INTEGER NOT NULL DEFAULT 1,
                `autoRetry` INTEGER NOT NULL DEFAULT 1,
                `numberOfRetries` INTEGER NOT NULL DEFAULT 1,
                `retryIntervalMins` INTEGER NOT NULL DEFAULT 2,
                `ussdTimeoutMillis` INTEGER NOT NULL DEFAULT 60000,
                `isDirty` INTEGER NOT NULL DEFAULT 0,
                `strictMode` INTEGER NOT NULL DEFAULT 0,
                `completionMessage` TEXT,
                PRIMARY KEY(`groupId`, `id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offers_new` (
                `id`, `groupId`, `name`, `ussdCode`, `price`, `type`, `tag`,
                `isActive`, `isVerified`, `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `isDirty`, `strictMode`,
                `completionMessage`
            )
            SELECT
                `id`, '', `name`, `ussdCode`, `price`, `type`, `tag`,
                `isActive`, `isVerified`, `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `isDirty`, `strictMode`,
                `completionMessage`
            FROM `offers`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_settings_tmp` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `groupId` TEXT NOT NULL DEFAULT '',
                `offerId` BLOB NOT NULL,
                `key` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                `updated_at` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_settings_tmp` (`id`, `groupId`, `offerId`, `key`, `value`, `updated_at`)
            SELECT `id`, '', `offerId`, `key`, `value`, `updated_at` FROM `offer_settings`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_transition_rules_tmp` (
                `id` BLOB NOT NULL,
                `groupId` TEXT NOT NULL DEFAULT '',
                `sourceOfferId` BLOB NOT NULL,
                `transactionStatus` TEXT NOT NULL,
                `nextOfferId` BLOB NOT NULL,
                `priority` INTEGER NOT NULL,
                `requireTopUp` INTEGER NOT NULL DEFAULT 0,
                `topUpMessage` TEXT,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_transition_rules_tmp` (
                `id`, `groupId`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            )
            SELECT
                `id`, '', `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            FROM `offer_transition_rules`
            """.trimIndent(),
        )

        database.execSQL("DROP TABLE `offer_settings`")
        database.execSQL("DROP TABLE `offer_transition_rules`")
        database.execSQL("DROP TABLE `offers`")
        database.execSQL("ALTER TABLE `offers_new` RENAME TO `offers`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_settings` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `groupId` TEXT NOT NULL DEFAULT '',
                `offerId` BLOB NOT NULL,
                `key` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                `updated_at` INTEGER NOT NULL,
                FOREIGN KEY(`groupId`, `offerId`) REFERENCES `offers`(`groupId`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_settings` (`id`, `groupId`, `offerId`, `key`, `value`, `updated_at`)
            SELECT `id`, `groupId`, `offerId`, `key`, `value`, `updated_at` FROM `offer_settings_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `offer_settings_tmp`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_transition_rules` (
                `id` BLOB NOT NULL,
                `groupId` TEXT NOT NULL DEFAULT '',
                `sourceOfferId` BLOB NOT NULL,
                `transactionStatus` TEXT NOT NULL,
                `nextOfferId` BLOB NOT NULL,
                `priority` INTEGER NOT NULL,
                `requireTopUp` INTEGER NOT NULL DEFAULT 0,
                `topUpMessage` TEXT,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`groupId`, `sourceOfferId`) REFERENCES `offers`(`groupId`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`groupId`, `nextOfferId`) REFERENCES `offers`(`groupId`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_transition_rules` (
                `id`, `groupId`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            )
            SELECT
                `id`, `groupId`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            FROM `offer_transition_rules_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `offer_transition_rules_tmp`")

        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_offer_settings_groupId_offerId_key` ON `offer_settings` (`groupId`, `offerId`, `key`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_offer_transition_rules_groupId_sourceOfferId_transactionStatus_nextOfferId` ON `offer_transition_rules` (`groupId`, `sourceOfferId`, `transactionStatus`, `nextOfferId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_offer_transition_rules_groupId_nextOfferId` ON `offer_transition_rules` (`groupId`, `nextOfferId`)",
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions_new` (
                `id` BLOB NOT NULL,
                `mpesaCode` TEXT,
                `customerId` INTEGER NOT NULL,
                `offerGroupId` TEXT,
                `offerId` BLOB,
                `recommendedSimForDialing` INTEGER,
                `amount` INTEGER NOT NULL,
                `mpesaMessage` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                `responseMessage` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `internalRetries` INTEGER,
                `externalRetries` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `deletedAt` INTEGER,
                `lastSynced` INTEGER,
                `parentTransactionId` BLOB,
                `reschedule_parentTransactionId` BLOB,
                `reschedule_rescheduleMode` TEXT,
                `reschedule_time` INTEGER,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`)
                    ON UPDATE NO ACTION ON DELETE NO ACTION,
                FOREIGN KEY(`offerGroupId`, `offerId`) REFERENCES `offers`(`groupId`, `id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transactions_new` (
                `id`, `mpesaCode`, `customerId`, `offerGroupId`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            )
            SELECT
                `id`, `mpesaCode`, `customerId`,
                CASE WHEN `offerId` IS NULL THEN NULL ELSE '' END,
                `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            FROM `transactions`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_history_tmp` (
                `id` BLOB NOT NULL,
                `transactionId` BLOB NOT NULL,
                `offerGroupId` TEXT,
                `offerId` BLOB,
                `response` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transaction_history_tmp` (
                `id`, `transactionId`, `offerGroupId`, `offerId`, `response`, `status`, `time`
            )
            SELECT
                `id`, `transactionId`,
                CASE WHEN `offerId` IS NULL THEN NULL ELSE '' END,
                `offerId`, `response`, `status`, `time`
            FROM `transaction_history`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transaction_history`")
        database.execSQL("DROP TABLE `transactions`")
        database.execSQL("ALTER TABLE `transactions_new` RENAME TO `transactions`")
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_history` (
                `id` BLOB NOT NULL,
                `transactionId` BLOB NOT NULL,
                `offerGroupId` TEXT,
                `offerId` BLOB,
                `response` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`transactionId`) REFERENCES `transactions`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`offerGroupId`, `offerId`) REFERENCES `offers`(`groupId`, `id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transaction_history` (
                `id`, `transactionId`, `offerGroupId`, `offerId`, `response`, `status`, `time`
            )
            SELECT `id`, `transactionId`, `offerGroupId`, `offerId`, `response`, `status`, `time`
            FROM `transaction_history_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transaction_history_tmp`")

        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerId` ON `transactions` (`customerId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerId_status_time` ON `transactions` (`customerId`, `status`, `time`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_offerGroupId_offerId` ON `transactions` (`offerGroupId`, `offerId`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_mpesaCode` ON `transactions` (`mpesaCode`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_parentTransactionId` ON `transactions` (`parentTransactionId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_history_offerGroupId_offerId` ON `transaction_history` (`offerGroupId`, `offerId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_history_transactionId_offerId_status` ON `transaction_history` (`transactionId`, `offerId`, `status`)",
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offers_new` (
                `id` BLOB NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `name` TEXT NOT NULL,
                `ussdCode` TEXT NOT NULL,
                `price` INTEGER NOT NULL,
                `type` TEXT NOT NULL DEFAULT 'VOICE',
                `tag` TEXT,
                `isActive` INTEGER NOT NULL DEFAULT 1,
                `isVerified` INTEGER NOT NULL DEFAULT 0,
                `autoReschedule` INTEGER DEFAULT 0,
                `autoRescheduleRunTime` TEXT DEFAULT '00:01',
                `autoRetryConnectionProblems` INTEGER NOT NULL DEFAULT 1,
                `autoRetry` INTEGER NOT NULL DEFAULT 1,
                `numberOfRetries` INTEGER NOT NULL DEFAULT 1,
                `retryIntervalMins` INTEGER NOT NULL DEFAULT 2,
                `ussdTimeoutMillis` INTEGER NOT NULL DEFAULT 60000,
                `isDirty` INTEGER NOT NULL DEFAULT 0,
                `strictMode` INTEGER NOT NULL DEFAULT 0,
                `completionMessage` TEXT,
                PRIMARY KEY(`namespace`, `id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offers_new` (
                `id`, `namespace`, `name`, `ussdCode`, `price`, `type`, `tag`,
                `isActive`, `isVerified`, `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `isDirty`, `strictMode`,
                `completionMessage`
            )
            SELECT
                `id`, `groupId`, `name`, `ussdCode`, `price`, `type`, `tag`,
                `isActive`, `isVerified`, `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `isDirty`, `strictMode`,
                `completionMessage`
            FROM `offers`
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_settings_tmp` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `offerId` BLOB NOT NULL,
                `key` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                `updated_at` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_settings_tmp` (`id`, `namespace`, `offerId`, `key`, `value`, `updated_at`)
            SELECT `id`, `groupId`, `offerId`, `key`, `value`, `updated_at` FROM `offer_settings`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_transition_rules_tmp` (
                `id` BLOB NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `sourceOfferId` BLOB NOT NULL,
                `transactionStatus` TEXT NOT NULL,
                `nextOfferId` BLOB NOT NULL,
                `priority` INTEGER NOT NULL,
                `requireTopUp` INTEGER NOT NULL DEFAULT 0,
                `topUpMessage` TEXT,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_transition_rules_tmp` (
                `id`, `namespace`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            )
            SELECT
                `id`, `groupId`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            FROM `offer_transition_rules`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions_tmp` (
                `id` BLOB NOT NULL,
                `mpesaCode` TEXT,
                `customerId` INTEGER NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `recommendedSimForDialing` INTEGER,
                `amount` INTEGER NOT NULL,
                `mpesaMessage` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                `responseMessage` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `internalRetries` INTEGER,
                `externalRetries` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `deletedAt` INTEGER,
                `lastSynced` INTEGER,
                `parentTransactionId` BLOB,
                `reschedule_parentTransactionId` BLOB,
                `reschedule_rescheduleMode` TEXT,
                `reschedule_time` INTEGER,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transactions_tmp` (
                `id`, `mpesaCode`, `customerId`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            )
            SELECT
                `id`, `mpesaCode`, `customerId`, `offerGroupId`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            FROM `transactions`
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_history_tmp` (
                `id` BLOB NOT NULL,
                `transactionId` BLOB NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `response` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transaction_history_tmp` (
                `id`, `transactionId`, `offerNamespace`, `offerId`, `response`, `status`, `time`
            )
            SELECT `id`, `transactionId`, `offerGroupId`, `offerId`, `response`, `status`, `time`
            FROM `transaction_history`
            """.trimIndent(),
        )

        database.execSQL("DROP TABLE `offer_settings`")
        database.execSQL("DROP TABLE `offer_transition_rules`")
        database.execSQL("DROP TABLE `transaction_history`")
        database.execSQL("DROP TABLE `transactions`")
        database.execSQL("DROP TABLE `offers`")
        database.execSQL("ALTER TABLE `offers_new` RENAME TO `offers`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_settings` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `offerId` BLOB NOT NULL,
                `key` TEXT NOT NULL,
                `value` TEXT NOT NULL,
                `updated_at` INTEGER NOT NULL,
                FOREIGN KEY(`namespace`, `offerId`) REFERENCES `offers`(`namespace`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_settings` (`id`, `namespace`, `offerId`, `key`, `value`, `updated_at`)
            SELECT `id`, `namespace`, `offerId`, `key`, `value`, `updated_at` FROM `offer_settings_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `offer_settings_tmp`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offer_transition_rules` (
                `id` BLOB NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `sourceOfferId` BLOB NOT NULL,
                `transactionStatus` TEXT NOT NULL,
                `nextOfferId` BLOB NOT NULL,
                `priority` INTEGER NOT NULL,
                `requireTopUp` INTEGER NOT NULL DEFAULT 0,
                `topUpMessage` TEXT,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`namespace`, `sourceOfferId`) REFERENCES `offers`(`namespace`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`namespace`, `nextOfferId`) REFERENCES `offers`(`namespace`, `id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offer_transition_rules` (
                `id`, `namespace`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            )
            SELECT
                `id`, `namespace`, `sourceOfferId`, `transactionStatus`, `nextOfferId`,
                `priority`, `requireTopUp`, `topUpMessage`
            FROM `offer_transition_rules_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `offer_transition_rules_tmp`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions` (
                `id` BLOB NOT NULL,
                `mpesaCode` TEXT,
                `customerId` INTEGER NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `recommendedSimForDialing` INTEGER,
                `amount` INTEGER NOT NULL,
                `mpesaMessage` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                `responseMessage` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `internalRetries` INTEGER,
                `externalRetries` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `deletedAt` INTEGER,
                `lastSynced` INTEGER,
                `parentTransactionId` BLOB,
                `reschedule_parentTransactionId` BLOB,
                `reschedule_rescheduleMode` TEXT,
                `reschedule_time` INTEGER,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`)
                    ON UPDATE NO ACTION ON DELETE NO ACTION,
                FOREIGN KEY(`offerNamespace`, `offerId`) REFERENCES `offers`(`namespace`, `id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transactions` (
                `id`, `mpesaCode`, `customerId`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            )
            SELECT
                `id`, `mpesaCode`, `customerId`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`,
                `responseMessage`, `status`, `type`, `internalRetries`, `externalRetries`,
                `createdAt`, `deletedAt`, `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            FROM `transactions_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transactions_tmp`")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transaction_history` (
                `id` BLOB NOT NULL,
                `transactionId` BLOB NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `response` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`transactionId`) REFERENCES `transactions`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`offerNamespace`, `offerId`) REFERENCES `offers`(`namespace`, `id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transaction_history` (
                `id`, `transactionId`, `offerNamespace`, `offerId`, `response`, `status`, `time`
            )
            SELECT `id`, `transactionId`, `offerNamespace`, `offerId`, `response`, `status`, `time`
            FROM `transaction_history_tmp`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transaction_history_tmp`")

        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_offer_settings_namespace_offerId_key` ON `offer_settings` (`namespace`, `offerId`, `key`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_offer_transition_rules_namespace_sourceOfferId_transactionStatus_nextOfferId` ON `offer_transition_rules` (`namespace`, `sourceOfferId`, `transactionStatus`, `nextOfferId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_offer_transition_rules_namespace_nextOfferId` ON `offer_transition_rules` (`namespace`, `nextOfferId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerId` ON `transactions` (`customerId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerId_status_time` ON `transactions` (`customerId`, `status`, `time`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_offerNamespace_offerId` ON `transactions` (`offerNamespace`, `offerId`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_mpesaCode` ON `transactions` (`mpesaCode`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_parentTransactionId` ON `transactions` (`parentTransactionId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_history_offerNamespace_offerId` ON `transaction_history` (`offerNamespace`, `offerId`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_history_transactionId_offerId_status` ON `transaction_history` (`transactionId`, `offerId`, `status`)",
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `subscription_packages`")
        database.execSQL("DROP TABLE IF EXISTS `subscription_plans`")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `site_link`")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `statistics`")
        database.execSQL("DROP TABLE IF EXISTS `commission_rates`")
        database.execSQL("DROP TABLE IF EXISTS `agent_commissions`")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `account_health`")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions_new` (
                `id` BLOB NOT NULL,
                `mpesaCode` TEXT,
                `customerPhone` TEXT NOT NULL,
                `customerName` TEXT NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `recommendedSimForDialing` INTEGER,
                `amount` INTEGER NOT NULL,
                `mpesaMessage` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                `responseMessage` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `internalRetries` INTEGER,
                `externalRetries` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `deletedAt` INTEGER,
                `lastSynced` INTEGER,
                `parentTransactionId` BLOB,
                `reschedule_parentTransactionId` BLOB,
                `reschedule_rescheduleMode` TEXT,
                `reschedule_time` INTEGER,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`offerNamespace`, `offerId`) REFERENCES `offers`(`namespace`, `id`) ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transactions_new` (
                `id`, `mpesaCode`, `customerPhone`, `customerName`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`, `responseMessage`,
                `status`, `type`, `internalRetries`, `externalRetries`, `createdAt`, `deletedAt`,
                `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_rescheduleMode`, `reschedule_time`
            )
            SELECT
                t.`id`, t.`mpesaCode`,
                COALESCE(c.`phone`, '0000000000'),
                COALESCE(c.`name`, COALESCE(c.`phone`, 'Unknown')),
                t.`offerNamespace`, t.`offerId`,
                t.`recommendedSimForDialing`, t.`amount`, t.`mpesaMessage`, t.`time`, t.`responseMessage`,
                t.`status`, t.`type`, t.`internalRetries`, t.`externalRetries`, t.`createdAt`, t.`deletedAt`,
                t.`lastSynced`, t.`parentTransactionId`,
                t.`reschedule_parentTransactionId`, t.`reschedule_rescheduleMode`, t.`reschedule_time`
            FROM `transactions` t
            LEFT JOIN `customers` c ON t.`customerId` = c.`id`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transactions`")
        database.execSQL("ALTER TABLE `transactions_new` RENAME TO `transactions`")
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerPhone` ON `transactions` (`customerPhone`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerPhone_status_time` ON `transactions` (`customerPhone`, `status`, `time`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_offerNamespace_offerId` ON `transactions` (`offerNamespace`, `offerId`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_mpesaCode` ON `transactions` (`mpesaCode`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_parentTransactionId` ON `transactions` (`parentTransactionId`)",
        )
        database.execSQL("DROP TABLE IF EXISTS `customers`")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `enhanced_auto_replies`")
        database.execSQL("DROP TABLE IF EXISTS `auto_replies`")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS `authorized_senders`")
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Drop client-owned AUTO_RENEW / ONCE mode; server owns renewal policy.
        database.execSQL(
            "DELETE FROM `transactions` WHERE `reschedule_rescheduleMode` = 'AUTO_RENEW'",
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `transactions_new` (
                `id` BLOB NOT NULL,
                `mpesaCode` TEXT,
                `customerPhone` TEXT NOT NULL,
                `customerName` TEXT NOT NULL,
                `offerNamespace` TEXT,
                `offerId` BLOB,
                `recommendedSimForDialing` INTEGER,
                `amount` INTEGER NOT NULL,
                `mpesaMessage` TEXT NOT NULL,
                `time` INTEGER NOT NULL,
                `responseMessage` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `internalRetries` INTEGER,
                `externalRetries` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `deletedAt` INTEGER,
                `lastSynced` INTEGER,
                `parentTransactionId` BLOB,
                `reschedule_parentTransactionId` BLOB,
                `reschedule_time` INTEGER,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`offerNamespace`, `offerId`) REFERENCES `offers`(`namespace`, `id`) ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `transactions_new` (
                `id`, `mpesaCode`, `customerPhone`, `customerName`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`, `responseMessage`,
                `status`, `type`, `internalRetries`, `externalRetries`, `createdAt`, `deletedAt`,
                `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_time`
            )
            SELECT
                `id`, `mpesaCode`, `customerPhone`, `customerName`, `offerNamespace`, `offerId`,
                `recommendedSimForDialing`, `amount`, `mpesaMessage`, `time`, `responseMessage`,
                `status`, `type`, `internalRetries`, `externalRetries`, `createdAt`, `deletedAt`,
                `lastSynced`, `parentTransactionId`,
                `reschedule_parentTransactionId`, `reschedule_time`
            FROM `transactions`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `transactions`")
        database.execSQL("ALTER TABLE `transactions_new` RENAME TO `transactions`")
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerPhone` ON `transactions` (`customerPhone`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_customerPhone_status_time` ON `transactions` (`customerPhone`, `status`, `time`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_offerNamespace_offerId` ON `transactions` (`offerNamespace`, `offerId`)",
        )
        database.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_mpesaCode` ON `transactions` (`mpesaCode`)",
        )
        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transactions_parentTransactionId` ON `transactions` (`parentTransactionId`)",
        )
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `offers_new` (
                `id` BLOB NOT NULL,
                `namespace` TEXT NOT NULL DEFAULT '',
                `name` TEXT NOT NULL,
                `ussdCode` TEXT NOT NULL,
                `price` INTEGER NOT NULL,
                `type` TEXT NOT NULL DEFAULT 'VOICE',
                `tag` TEXT,
                `autoReschedule` INTEGER DEFAULT 0,
                `autoRescheduleRunTime` TEXT DEFAULT '00:01',
                `autoRetryConnectionProblems` INTEGER NOT NULL DEFAULT 1,
                `autoRetry` INTEGER NOT NULL DEFAULT 1,
                `numberOfRetries` INTEGER NOT NULL DEFAULT 1,
                `retryIntervalMins` INTEGER NOT NULL DEFAULT 2,
                `ussdTimeoutMillis` INTEGER NOT NULL DEFAULT 60000,
                `strictMode` INTEGER NOT NULL DEFAULT 0,
                `completionMessage` TEXT,
                PRIMARY KEY(`namespace`, `id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            INSERT INTO `offers_new` (
                `id`, `namespace`, `name`, `ussdCode`, `price`, `type`, `tag`,
                `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `strictMode`,
                `completionMessage`
            )
            SELECT
                `id`, `namespace`, `name`, `ussdCode`, `price`, `type`, `tag`,
                `autoReschedule`, `autoRescheduleRunTime`,
                `autoRetryConnectionProblems`, `autoRetry`, `numberOfRetries`,
                `retryIntervalMins`, `ussdTimeoutMillis`, `strictMode`,
                `completionMessage`
            FROM `offers`
            """.trimIndent(),
        )
        database.execSQL("DROP TABLE `offers`")
        database.execSQL("ALTER TABLE `offers_new` RENAME TO `offers`")
    }
}
