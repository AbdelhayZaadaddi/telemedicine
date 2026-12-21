package com.auto.telemedicine.service.dossier;

// The file formats accepted as medical documents. The format is read from the first bytes of
// the file: the name and type announced by the browser cannot be trusted.
public enum TypeFichier {

    PDF("pdf", "application/pdf", new byte[]{'%', 'P', 'D', 'F'}),
    PNG("png", "image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G'}),
    JPEG("jpg", "image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    private final String extension;
    private final String contentType;
    private final byte[] signature;

    TypeFichier(String extension, String contentType, byte[] signature) {
        this.extension = extension;
        this.contentType = contentType;
        this.signature = signature;
    }

    // null if the content is none of the accepted formats
    public static TypeFichier reconnaitre(byte[] contenu) {
        for (TypeFichier type : values()) {
            int n = type.signature.length;
            if (contenu.length >= n && java.util.Arrays.equals(contenu, 0, n, type.signature, 0, n)) {
                return type;
            }
        }
        return null;
    }

    public String extension() {
        return extension;
    }

    public String contentType() {
        return contentType;
    }
}
