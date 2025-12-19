from PIL import Image
import sys
import os

def resize_image(input_path, output_path):
    try:
        if not os.path.exists(input_path):
            print(f"Error: Input file not found: {input_path}")
            return

        img = Image.open(input_path)
        # Resize to 512x512 using high-quality resampling
        img = img.resize((512, 512), Image.Resampling.LANCZOS)
        img.save(output_path, "PNG")
        print(f"Success: Saved to {output_path}")
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python resize_icon.py <input_path> <output_path>")
    else:
        resize_image(sys.argv[1], sys.argv[2])
