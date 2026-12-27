package com.lukeneedham.bar.contacts

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.common.logger.Logger
import java.io.File
import kotlinx.coroutines.CompletableDeferred

/**
 * Asks for the contacts permission when it is missing, then shows the phone's contact picker with one row for each phone number, and answers
 * [pending] with the person picked and a copy of their photo. It has no screen of its own, and closes once the user has answered.
 */
class ContactPickActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (pending == null) {
            finish()
            return
        }
        if (savedInstanceState != null) return
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            showPicker()
        } else {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), permissionRequest)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            showPicker()
        } else {
            answer(PickResult.PermissionDenied)
        }
    }

    @Deprecated("The picker answers through the activity, as this activity has no screen to put a launcher in")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        answer(if (resultCode == RESULT_OK && uri != null) read(uri) else PickResult.Cancelled)
    }

    private fun showPicker() {
        startActivityForResult(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI), pickRequest)
    }

    private fun read(row: Uri): PickResult {
        val columns = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI,
        )
        return try {
            contentResolver.query(row, columns, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return PickResult.Cancelled
                val name = cursor.getString(0).orEmpty()
                val number = PhoneNumbers.international(cursor.getString(2), cursor.getString(1)) ?: return PickResult.Cancelled
                val photoPath = cursor.getString(3)?.let { copyPhoto(Uri.parse(it), number) }
                PickResult.Picked(SavedContact(number = number, name = name, app = ChatApp.Signal, photoPath = photoPath))
            } ?: PickResult.Cancelled
        } catch (e: SecurityException) {
            Logger.e("Could not read the contact picked", e, tag = "Contacts")
            PickResult.PermissionDenied
        }
    }

    private fun copyPhoto(photo: Uri, number: String): String? = try {
        val file = File(photoDirectory(this).apply { mkdirs() }, "${number.filter { it.isDigit() }}.jpg")
        contentResolver.openInputStream(photo)?.use { input -> file.outputStream().use { input.copyTo(it) } }
        file.absolutePath.takeIf { file.length() > 0 }
    } catch (e: Exception) {
        Logger.e("Could not keep the photo of the contact", e, tag = "Contacts")
        null
    }

    private fun answer(result: PickResult) {
        pending?.complete(result)
        pending = null
        finish()
    }

    override fun onDestroy() {
        // Closed by the system or by back with no answer
        pending?.complete(PickResult.Cancelled)
        pending = null
        super.onDestroy()
    }

    companion object {
        private const val permissionRequest = 1
        private const val pickRequest = 2

        @Volatile
        private var pending: CompletableDeferred<PickResult>? = null

        fun photoDirectory(context: Context) = File(context.filesDir, "contact-photos")

        /** Starts the picker and waits for the answer. */
        suspend fun pick(context: Context): PickResult {
            val answer = CompletableDeferred<PickResult>()
            pending = answer
            context.startActivity(Intent(context, ContactPickActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return answer.await()
        }
    }
}
