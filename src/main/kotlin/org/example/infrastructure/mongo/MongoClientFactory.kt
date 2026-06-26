package org.example.infrastructure.mongo

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.MongoSecurityException
import com.mongodb.MongoTimeoutException
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import org.bson.Document
import java.util.concurrent.TimeUnit

object MongoClientFactory {
    fun connect(uri: String): MongoClient {
        val settings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(uri))
            .applyToClusterSettings {
                it.serverSelectionTimeout(10, TimeUnit.SECONDS)
            }
            .applyToSocketSettings {
                it.connectTimeout(10, TimeUnit.SECONDS)
            }
            .build()

        val client = MongoClients.create(settings)
        try {
            client.getDatabase("admin").runCommand(Document("ping", 1))
        } catch (error: MongoTimeoutException) {
            client.close()
            throw IllegalStateException(mongoConnectionHelp(error), error)
        } catch (error: MongoSecurityException) {
            client.close()
            throw IllegalStateException(mongoAuthHelp(error), error)
        } catch (error: RuntimeException) {
            client.close()
            throw IllegalStateException("MongoDB connection check failed: ${error.message}", error)
        }
        return client
    }

    private fun mongoConnectionHelp(error: MongoTimeoutException): String =
        """
        MongoDB Atlas is unreachable from this machine.

        Check Atlas Network Access:
        1. Open MongoDB Atlas -> Security -> Network Access.
        2. Add your current IP address, or temporarily add 0.0.0.0/0 for testing.
        3. Make sure your network/firewall allows outbound TCP connections to port 27017.
        4. Verify that MONGO_URI uses the Java driver string: mongodb+srv://...mongodb.net/...

        Driver error: ${error.message}
        """.trimIndent()

    private fun mongoAuthHelp(error: MongoSecurityException): String =
        """
        MongoDB Atlas rejected the username or password.

        Check Atlas Database Access:
        1. Open MongoDB Atlas -> Security -> Database Access.
        2. Verify that this database user exists and the password is correct.
        3. If the password contains special characters like @, :, /, ?, #, [, ], %, encode them in MONGO_URI.
        4. For Atlas database users, authSource is usually admin.
        5. If Atlas still rejects auth, add authMechanism=SCRAM-SHA-256 to MONGO_URI.

        Driver error: ${error.message}
        """.trimIndent()
}
