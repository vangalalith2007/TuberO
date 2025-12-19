import base64
from Crypto.Cipher import AES
from Crypto.Util.Padding import pad

# Configuration
# MUST match the key in SecurityUtils.kt
KEY = b"TuberoSecureKey!"  # 16 bytes for AES-128
IV = b"TuberoSecureInit"   # 16 bytes for IV

def encrypt_upi(upi_id):
    cipher = AES.new(KEY, AES.MODE_CBC, IV)
    encrypted_bytes = cipher.encrypt(pad(upi_id.encode('utf-8'), AES.block_size))
    encrypted_base64 = base64.b64encode(encrypted_bytes).decode('utf-8')
    return encrypted_base64

if __name__ == "__main__":
    print("--- Tubero UPI Encrypter ---")
    print(f"Key: {KEY.decode()}")
    print(f"IV:  {IV.decode()}")
    print("-" * 30)
    
    while True:
        upi_input = input("\nEnter UPI ID to encrypt (or 'q' to quit): ").strip()
        if upi_input.lower() == 'q':
            break
            
        if not upi_input:
            continue
            
        try:
            encrypted = encrypt_upi(upi_input)
            print(f"\nOriginal:  {upi_input}")
            print(f"Encrypted: {encrypted}")
            print("\nCopy the 'Encrypted' string above to Firestore:")
            print("Collection: config")
            print("Document:   payment")
            print("Field:      upi_id")
        except Exception as e:
            print(f"Error: {e}")
