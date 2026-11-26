
package com.bondhubazar.bondhufilestorage;

// Android Context ব্যবহার করার জন্য
import android.content.Context;

// Gallery বা অন্য Content Provider থেকে ছবি পড়ার জন্য
import android.net.Uri;

// File তৈরি, পড়া, লেখা ও Delete করার জন্য
import java.io.File;

// ছবি বা ফাইল পড়ার জন্য InputStream
import java.io.InputStream;

// ফাইল লেখার জন্য OutputStream
import java.io.OutputStream;

// ফাইল Copy করার সময় Error ধরার জন্য
import java.io.IOException;

// App Inventor Extension-এর মূল ক্লাস
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;

// App Inventor-এর Form ব্যবহার করার জন্য
import com.google.appinventor.components.runtime.Form;

// Extension তৈরি করার Annotation
import com.google.appinventor.components.annotations.Extension;

// Kodular/App Inventor Block তৈরি করার Annotation
import com.google.appinventor.components.annotations.SimpleFunction;

// Block-এর Event তৈরি করার Annotation
import com.google.appinventor.components.annotations.SimpleEvent;

// Block-এ Method-এর Return Value দেখানোর জন্য
import com.google.appinventor.components.annotations.ReturnType;

// Event পাঠানোর জন্য
import com.google.appinventor.components.runtime.EventDispatcher;


// Extension-এর পরিচয়
@Extension(
    description = "ফোনের Internal Storage-এ ছবি ও ফাইল সংরক্ষণ এবং পরিচালনা করে"
)

public class BondhuFileStorage
        extends AndroidNonvisibleComponent {

    // Android-এর Context সংরক্ষণ
    private Context context;


    // ==============================
    // Constructor
    // ==============================

    public BondhuFileStorage(Form form) {

        // App Inventor-এর Form-কে Parent হিসেবে সেট করা
        super(form);

        // Android Context সংরক্ষণ
        context = form;
    }


    // ==============================
    // Folder তৈরি
    // ==============================

    @SimpleFunction(
        description = "App-এর Internal Storage-এ নির্দিষ্ট Folder তৈরি করে"
    )
    public String CreateFolder(String folderName) {

        // নিরাপদ Folder Name তৈরি
        String safeName = sanitizeName(folderName);

        // App-এর Private Internal Storage-এ Folder তৈরি
        File folder = context.getDir(
                safeName,
                Context.MODE_PRIVATE
        );

        // Folder তৈরি না হলে Error Event পাঠানো
        if (!folder.exists() && !folder.mkdirs()) {

            FileError("Folder তৈরি করা যায়নি");

            return "";
        }

        // Folder-এর Path ফেরত
        return folder.getAbsolutePath();
    }


    // ==============================
    // Gallery URI থেকে ছবি Save
    // ==============================

    @SimpleFunction(
        description = "Gallery-এর URI থেকে ছবি Internal Storage-এ Save করে"
    )
    public String SaveImageFromUri(
            String imageUri,
            String fileName,
            String folderName
    ) {

        // ছবির URI-কে Android Uri-তে রূপান্তর
        Uri uri = Uri.parse(imageUri);

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // File Name-এর শেষে Extension না থাকলে JPG যোগ
        if (!safeFile.contains(".")) {
            safeFile = safeFile + ".jpg";
        }

        // Internal Storage-এর Folder তৈরি
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // Folder না থাকলে তৈরি করার চেষ্টা
        if (!folder.exists() && !folder.mkdirs()) {

            FileError("ছবি রাখার Folder তৈরি করা যায়নি");

            return "";
        }

        // ছবির Destination File তৈরি
        File destination = new File(
                folder,
                safeFile
        );

        // ছবি পড়া ও লেখা করার Stream
        InputStream input = null;
        OutputStream output = null;

        try {

            // Gallery URI থেকে ছবি পড়া
            input = context.getContentResolver()
                    .openInputStream(uri);

            // URI থেকে Input Stream না পেলে Error
            if (input == null) {

                FileError("ছবি পড়া যায়নি");

                return "";
            }

            // Destination File-এ লেখা শুরু
            output = new java.io.FileOutputStream(destination);

            // Copy করার জন্য Buffer তৈরি
            byte[] buffer = new byte[8192];

            // কত Byte পড়া হয়েছে
            int length;

            // যতক্ষণ ছবি পড়া যায় ততক্ষণ Copy
            while ((length = input.read(buffer)) != -1) {

                // Destination File-এ ছবি লেখা
                output.write(buffer, 0, length);
            }

            // লেখা সম্পূর্ণ করা
            output.flush();

            // ছবি Save Event পাঠানো
            FileSaved(
                    destination.getAbsolutePath(),
                    destination.length()
            );

            // Save হওয়া ছবির Path ফেরত
            return destination.getAbsolutePath();

        } catch (Exception e) {

            // কোনো সমস্যা হলে Error Event পাঠানো
            FileError(e.toString());

            // Path পাওয়া যায়নি
            return "";

        } finally {

            // Input Stream বন্ধ
            try {
                if (input != null) input.close();
            } catch (Exception e) {
                // Stream বন্ধ করার Error উপেক্ষা
            }

            // Output Stream বন্ধ
            try {
                if (output != null) output.close();
            } catch (Exception e) {
                // Stream বন্ধ করার Error উপেক্ষা
            }
        }
    }


    // ==============================
    // Text File Save
    // ==============================

    @SimpleFunction(
        description = "Internal Storage-এ Text File Save করে"
    )
    public String SaveTextFile(
            String folderName,
            String fileName,
            String text
    ) {

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder তৈরি
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // Folder না থাকলে তৈরি
        if (!folder.exists()) {
            folder.mkdirs();
        }

        // File তৈরি
        File file = new File(
                folder,
                safeFile
        );

        try {

            // Text File-এ লেখা
            java.io.FileOutputStream output =
                    new java.io.FileOutputStream(file);

            // UTF-8 ব্যবহার করে বাংলা Text লেখা
            output.write(
                    text.getBytes("UTF-8")
            );

            // File বন্ধ
            output.close();

            // File Save Event
            FileSaved(
                    file.getAbsolutePath(),
                    file.length()
            );

            // File-এর Path ফেরত
            return file.getAbsolutePath();

        } catch (Exception e) {

            // Error Event পাঠানো
            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // Text File Read
    // ==============================

    @SimpleFunction(
        description = "Internal Storage থেকে Text File পড়ে"
    )
    public String ReadTextFile(
            String folderName,
            String fileName
    ) {

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder খোঁজা
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // File-এর অবস্থান
        File file = new File(
                folder,
                safeFile
        );

        // File না থাকলে খালি Text ফেরত
        if (!file.exists()) {
            return "";
        }

        try {

            // File পড়ার Scanner
            java.util.Scanner scanner =
                    new java.util.Scanner(
                            file,
                            "UTF-8"
                    );

            // String তৈরি
            StringBuilder text = new StringBuilder();

            // File-এর প্রতিটি লাইন পড়া
            while (scanner.hasNextLine()) {

                // লাইন পড়া
                text.append(scanner.nextLine());

                // নতুন লাইন যোগ
                text.append("\n");
            }

            // Scanner বন্ধ
            scanner.close();

            // সম্পূর্ণ Text ফেরত
            return text.toString();

        } catch (Exception e) {

            // Error Event
            FileError(e.toString());

            return "";
        }
    }


    // ==============================
    // File Path
    // ==============================

    @SimpleFunction(
        description = "Internal Storage-এর নির্দিষ্ট File-এর Path ফেরত দেয়"
    )
    public String GetFilePath(
            String folderName,
            String fileName
    ) {

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder-এর Path
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // File-এর Path
        File file = new File(
                folder,
                safeFile
        );

        // Path ফেরত
        return file.getAbsolutePath();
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

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder খোঁজা
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // File খোঁজা
        File file = new File(
                folder,
                safeFile
        );

        // File থাকলে True ফেরত
        return file.exists();
    }


    // ==============================
    // File Delete
    // ==============================

    @SimpleFunction(
        description = "Internal Storage থেকে নির্দিষ্ট File Delete করে"
    )
    public boolean DeleteFile(
            String folderName,
            String fileName
    ) {

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder খোঁজা
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // File তৈরি বা খোঁজা
        File file = new File(
                folder,
                safeFile
        );

        // File থাকলে Delete করার চেষ্টা
        if (file.exists()) {

            // Delete সফল হলে Event পাঠানো
            if (file.delete()) {

                FileDeleted(
                        file.getAbsolutePath()
                );

                return true;
            }
        }

        // Delete ব্যর্থ
        return false;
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

        // Folder Name নিরাপদ করা
        String safeFolder = sanitizeName(folderName);

        // File Name নিরাপদ করা
        String safeFile = sanitizeName(fileName);

        // Folder খোঁজা
        File folder = context.getDir(
                safeFolder,
                Context.MODE_PRIVATE
        );

        // File তৈরি বা খোঁজা
        File file = new File(
                folder,
                safeFile
        );

        // File থাকলে Size ফেরত
        if (file.exists()) {
            return file.length();
        }

        // File না থাকলে 0
        return 0;
    }


    // ==============================
    // File Copy
    // ==============================

    @SimpleFunction(
        description = "Internal Storage-এর একটি File অন্য নামে Copy করে"
    )
    public String CopyFile(
            String sourceFolder,
            String sourceFile,
            String destinationFolder,
            String destinationFile
    ) {

        // Source Folder নিরাপদ করা
        String safeSourceFolder =
                sanitizeName(sourceFolder);

        // Source File নিরাপদ করা
        String safeSourceFile =
                sanitizeName(sourceFile);

        // Destination Folder নিরাপদ করা
        String safeDestinationFolder =
                sanitizeName(destinationFolder);

        // Destination File নিরাপদ করা
        String safeDestinationFile =
                sanitizeName(destinationFile);

        // Source Folder খোঁজা
        File sourceDir = context.getDir(
                safeSourceFolder,
                Context.MODE_PRIVATE
        );

        // Source File তৈরি
        File source = new File(
                sourceDir,
                safeSourceFile
        );

        // Source File না থাকলে Error
        if (!source.exists()) {

            FileError("Copy করার Source File পাওয়া যায়নি");

            return "";
        }

        // Destination Folder তৈরি
        File destinationDir = context.getDir(
                safeDestinationFolder,
                Context.MODE_PRIVATE
        );

        // Folder না থাকলে তৈরি
        if (!destinationDir.exists()) {
            destinationDir.mkdirs();
        }

        // Destination File তৈরি
        File destination = new File(
                destinationDir,
                safeDestinationFile
        );

        // Stream তৈরি
        InputStream input = null;
        OutputStream output = null;

        try {

            // Source File পড়া
            input = new java.io.FileInputStream(source);

            // Destination File-এ লেখা
            output = new java.io.FileOutputStream(destination);

            // Buffer তৈরি
            byte[] buffer = new byte[8192];

            // পড়া Byte
            int length;

            // Copy শুরু
            while ((length = input.read(buffer)) != -1) {

                // Destination-এ লেখা
                output.write(buffer, 0, length);
            }

            // লেখা সম্পূর্ণ
            output.flush();

            // Copy Event পাঠানো
            FileSaved(
                    destination.getAbsolutePath(),
                    destination.length()
            );

            // Destination Path ফেরত
            return destination.getAbsolutePath();

        } catch (Exception e) {

            // Error Event
            FileError(e.toString());

            return "";

        } finally {

            // Input Stream বন্ধ
            try {
                if (input != null) input.close();
            } catch (Exception e) {
                // Error উপেক্ষা
            }

            // Output Stream বন্ধ
            try {
                if (output != null) output.close();
            } catch (Exception e) {
                // Error উপেক্ষা
            }
        }
    }


    // ==============================
    // নিরাপদ Folder ও File Name
    // ==============================

    // File Name-এর মধ্যে Path Traversal আটকানোর জন্য
    private String sanitizeName(String name) {

        // Null বা খালি Name হলে Default Name
        if (name == null || name.trim().isEmpty()) {
            return "default";
        }

        // Path Separator ও বিপজ্জনক অংশ বাদ
        String safeName = name
                .replace("/", "_")
                .replace("\\", "_")
                .replace("..", "_")
                .trim();

        // নিরাপদ Name ফেরত
        return safeName;
    }


    // ==============================
    // File Saved Event
    // ==============================

    @SimpleEvent(
        description = "File Save হলে এই Event চালু হয়"
    )
    public void FileSaved(
            String path,
            long size
    ) {

        // Kodular-এ FileSaved Event পাঠানো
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
        description = "File Delete হলে এই Event চালু হয়"
    )
    public void FileDeleted(String path) {

        // Kodular-এ FileDeleted Event পাঠানো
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
        description = "File-এর কাজ করতে সমস্যা হলে এই Event চালু হয়"
    )
    public void FileError(String message) {

        // Kodular-এ FileError Event পাঠানো
        EventDispatcher.dispatchEvent(
                this,
                "FileError",
                message
        );
    }

}
