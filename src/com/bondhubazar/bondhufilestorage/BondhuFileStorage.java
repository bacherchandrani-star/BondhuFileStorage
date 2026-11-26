
package com.bondhubazar.bondhufilestorage;

// ==============================
// Android Imports
// ==============================

import android.content.Context;
import android.net.Uri;

// ==============================
// Java File Imports
// ==============================

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.FileInputStream;

// ==============================
// App Inventor Imports
// ==============================

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;

import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.Form;
import com.google.appinventor.components.runtime.EventDispatcher;


// ==============================
// Extension পরিচয়
// ==============================

@Extension(
    description = "ফোনের Internal Storage-এ ছবি ও ফাইল সংরক্ষণ এবং পরিচালনা করে"
)

public class BondhuFileStorage extends AndroidNonvisibleComponent {

    // Android Context
    private Context context;


    // ==============================
    // Constructor
    // ==============================

    public BondhuFileStorage(Form form) {

        super(form);

        context = form;
    }


    // ==============================
    // Folder তৈরি
    // ==============================

    @SimpleFunction(
        description = "App-এর Internal Storage-এ Folder তৈরি করে"
    )
    public String CreateFolder(String folderName) {

        try {

            String safeName = sanitizeName(folderName);

            File folder = context.getDir(
                safeName,
                Context.MODE_PRIVATE
            );

            if (!folder.exists() && !folder.mkdirs()) {

                FileError("Folder তৈরি করা যায়নি");

                return "";
            }

            if (!folder.isDirectory()) {

                FileError("নির্দিষ্ট Path একটি Folder নয়");

                return "";
            }

            return folder.getAbsolutePath();

        } catch (Exception e) {

            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // Gallery URI থেকে ছবি Save
    // ==============================

    @SimpleFunction(
        description = "Gallery URI থেকে ছবি Internal Storage-এ Save করে"
    )
    public String SaveImageFromUri(
        String imageUri,
        String fileName,
        String folderName
    ) {

        if (imageUri == null || imageUri.trim().isEmpty()) {

            FileError("ছবির URI খালি");

            return "";
        }

        InputStream input = null;
        OutputStream output = null;

        File destination = null;

        try {

            // URI তৈরি
            Uri uri = Uri.parse(imageUri);

            // Folder তৈরি
            File folder = context.getDir(
                sanitizeName(folderName),
                Context.MODE_PRIVATE
            );

            if (!folder.exists() && !folder.mkdirs()) {

                FileError("ছবি রাখার Folder তৈরি করা যায়নি");

                return "";
            }

            // File Name নিরাপদ করা
            String safeFile = sanitizeName(fileName);

            // Extension না থাকলে JPG
            if (!safeFile.contains(".")) {
                safeFile += ".jpg";
            }

            destination = new File(folder, safeFile);

            // Gallery থেকে ছবি পড়া
            input = context.getContentResolver()
                .openInputStream(uri);

            if (input == null) {

                FileError("ছবি পড়া যায়নি");

                return "";
            }

            // File-এ লেখা
            output = new FileOutputStream(destination);

            copyStream(input, output);

            output.flush();

            // Stream বন্ধ
            output.close();
            output = null;

            input.close();
            input = null;

            // Save Event
            FileSaved(
                destination.getAbsolutePath(),
                destination.length()
            );

            return destination.getAbsolutePath();

        } catch (Exception e) {

            if (destination != null && destination.exists()) {
                destination.delete();
            }

            FileError(e.toString());

            return "";

        } finally {

            closeStream(input);
            closeStream(output);
        }
    }


    // ==============================
    // Text File Save
    // ==============================

    @SimpleFunction(
        description = "Internal Storage-এ বাংলা Text File Save করে"
    )
    public String SaveTextFile(
        String folderName,
        String fileName,
        String text
    ) {

        File file = null;

        try {

            // Folder তৈরি
            File folder = context.getDir(
                sanitizeName(folderName),
                Context.MODE_PRIVATE
            );

            if (!folder.exists() && !folder.mkdirs()) {

                FileError("Text File Folder তৈরি করা যায়নি");

                return "";
            }

            // File তৈরি
            file = new File(
                folder,
                sanitizeName(fileName)
            );

            // UTF-8 Text লেখা
            try (FileOutputStream output =
                    new FileOutputStream(file)) {

                String content = text == null ? "" : text;

                output.write(content.getBytes("UTF-8"));

                output.flush();
            }

            FileSaved(
                file.getAbsolutePath(),
                file.length()
            );

            return file.getAbsolutePath();

        } catch (Exception e) {

            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // Text File Read
    // ==============================

    @SimpleFunction(
        description = "Internal Storage থেকে বাংলা Text File পড়ে"
    )
    public String ReadTextFile(
        String folderName,
        String fileName
    ) {

        File file = getFile(folderName, fileName);

        if (!file.exists() || !file.isFile()) {
            return "";
        }

        try {

            StringBuilder text = new StringBuilder();

            try (InputStream input = new FileInputStream(file)) {

                byte[] buffer = new byte[8192];

                int length;

                while ((length = input.read(buffer)) != -1) {

                    text.append(
                        new String(buffer, 0, length, "UTF-8")
                    );
                }
            }

            return text.toString();

        } catch (Exception e) {

            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // File Path
    // ==============================

    @SimpleFunction(
        description = "File-এর Internal Storage Path ফেরত দেয়"
    )
    public String GetFilePath(
        String folderName,
        String fileName
    ) {

        return getFile(
            folderName,
            fileName
        ).getAbsolutePath();
    }


    // ==============================
    // File আছে কিনা পরীক্ষা
    // ==============================

    @SimpleFunction(
        description = "Internal Storage-এ File আছে কিনা পরীক্ষা করে"
    )
    public boolean FileExists(
        String folderName,
        String fileName
    ) {

        File file = getFile(folderName, fileName);

        return file.exists() && file.isFile();
    }


    // ==============================
    // File Delete
    // ==============================

    @SimpleFunction(
        description = "Internal Storage থেকে File Delete করে"
    )
    public boolean DeleteFile(
        String folderName,
        String fileName
    ) {

        File file = getFile(folderName, fileName);

        if (!file.exists() || !file.isFile()) {
            return false;
        }

        try {

            if (file.delete()) {

                FileDeleted(file.getAbsolutePath());

                return true;
            }

            FileError("File Delete করা যায়নি");

            return false;

        } catch (Exception e) {

            FileError(e.toString());

            return false;
        }
    }


    // ==============================
    // File Size
    // ==============================

    @SimpleFunction(
        description = "File-এর Size Byte হিসেবে ফেরত দেয়"
    )
    public long GetFileSize(
        String folderName,
        String fileName
    ) {

        File file = getFile(folderName, fileName);

        if (file.exists() && file.isFile()) {
            return file.length();
        }

        return 0;
    }


    // ==============================
    // File Copy
    // ==============================

    @SimpleFunction(
        description = "একটি Internal File অন্য Folder বা নামে Copy করে"
    )
    public String CopyFile(
        String sourceFolder,
        String sourceFile,
        String destinationFolder,
        String destinationFile
    ) {

        File source = getFile(
            sourceFolder,
            sourceFile
        );

        if (!source.exists() || !source.isFile()) {

            FileError("Copy করার Source File পাওয়া যায়নি");

            return "";
        }

        File destination = null;

        try {

            // Destination Folder
            File destinationDir = context.getDir(
                sanitizeName(destinationFolder),
                Context.MODE_PRIVATE
            );

            if (!destinationDir.exists() &&
                !destinationDir.mkdirs()) {

                FileError("Destination Folder তৈরি করা যায়নি");

                return "";
            }

            // Destination File
            destination = new File(
                destinationDir,
                sanitizeName(destinationFile)
            );

            // একই File-এ Copy আটকানো
            if (source.getCanonicalPath().equals(
                    destination.getCanonicalPath())) {

                FileError("Source এবং Destination একই File");

                return "";
            }

            // Copy
            try (
                InputStream input = new FileInputStream(source);
                OutputStream output = new FileOutputStream(destination)
            ) {

                copyStream(input, output);

                output.flush();
            }

            FileSaved(
                destination.getAbsolutePath(),
                destination.length()
            );

            return destination.getAbsolutePath();

        } catch (Exception e) {

            if (destination != null && destination.exists()) {
                destination.delete();
            }

            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // Internal Helper: File খোঁজা
    // ==============================

    private File getFile(
        String folderName,
        String fileName
    ) {

        File folder = context.getDir(
            sanitizeName(folderName),
            Context.MODE_PRIVATE
        );

        return new File(
            folder,
            sanitizeName(fileName)
        );
    }


    // ==============================
    // Internal Helper: Stream Copy
    // ==============================

    private void copyStream(
        InputStream input,
        OutputStream output
    ) throws java.io.IOException {

        byte[] buffer = new byte[8192];

        int length;

        while ((length = input.read(buffer)) != -1) {

            output.write(
                buffer,
                0,
                length
            );
        }
    }


    // ==============================
    // Internal Helper: Stream Close
    // ==============================

    private void closeStream(
        java.io.Closeable stream
    ) {

        try {

            if (stream != null) {
                stream.close();
            }

        } catch (Exception e) {
            // Stream বন্ধ করার Error উপেক্ষা
        }
    }


    // ==============================
    // Internal Helper: নিরাপদ Name
    // ==============================

    private String sanitizeName(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "default";
        }

        String safeName = name.trim()
            .replace("/", "_")
            .replace("\\", "_")
            .replace("..", "_");

        // File বা Folder Name-এর বিশেষ সমস্যা আটকানো
        if (safeName.equals(".") ||
            safeName.isEmpty()) {

            return "default";
        }

        return safeName;
    }


    // ==============================
    // File Saved Event
    // ==============================

    @SimpleEvent(
        description = "File Save বা Copy সফল হলে Event চালু হয়"
    )
    public void FileSaved(
        String path,
        long size
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "FileSaved",
            path,
            size
        );
    }


    // ==============================
    // File Deleted Event
    // ==============================

    @SimpleEvent(
        description = "File Delete সফল হলে Event চালু হয়"
    )
    public void FileDeleted(String path) {

        EventDispatcher.dispatchEvent(
            this,
            "FileDeleted",
            path
        );
    }


    // ==============================
    // File Error Event
    // ==============================

    @SimpleEvent(
        description = "File পরিচালনায় সমস্যা হলে Event চালু হয়"
    )
    public void FileError(String message) {

        EventDispatcher.dispatchEvent(
            this,
            "FileError",
            message
        );
    }

}
