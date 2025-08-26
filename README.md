# Secure Mail ✉️🔐

A lightweight **email client + server simulation** built with **Java** and a browser-based frontend.  
This project demonstrates **SMTP & IMAP protocols**, **encryption/decryption**, and a simple **local email system**.

---

## 🚀 Features
- 🔑 **User Authentication** – Register & Login system
- 📩 **Send & Receive Emails** – Custom SMTP & IMAP protocol in Java
- 🔒 **Encryption/Decryption** – 
  - AES (Java backend, CryptoUtil class) 
  - Caesar Cipher (browser frontend)
- 🗄 **LocalStorage Support** – Emails and users stored in browser storage
- 📜 **Inbox Management** – View, compose, and delete mails
- 🌗 **Dark/Light Mode** – Toggle UI theme in frontend

---

## 🛠 Technology Stack
### Backend (Java)
- **Java SE (Core Java)**  
- **Socket Programming** (SMTP/IMAP server)  
- **SSL/TLS Sockets** (`javax.net.ssl.SSLServerSocket`)  

### Frontend
- **HTML5, CSS3, JavaScript**
- **LocalStorage** (client-side persistence)
- **Vanilla JS Encryption (Caesar Cipher)**

---

## 📊 Data Structures Used
- **ArrayList / List** → Manage multiple users and emails  
- **HashMap / Map** → Store credentials for authentication  
- **String[]** → Store multiple recipient email addresses  
- **Serializable objects (Email class)** → Transfer email data over sockets  
- **File storage (`userDatabase.ser`)** → User database persistence  

---

## 🖥 How to Run

###  Browser-only (No backend needed)

