from PIL import Image
import sys
import os

def crop_center(input_path, output_path):
    try:
        if not os.path.exists(input_path):
            print(f"Error: Input file not found: {input_path}")
            return

        img = Image.open(input_path)
        width, height = img.size
        
        target_width = 1024
        target_height = 500

        if width != target_width:
            img = img.resize((target_width, int(height * (target_width / width))), Image.Resampling.LANCZOS)
            width, height = img.size

        left = (width - target_width) / 2
        top = (height - target_height) / 2
        right = (width + target_width) / 2
        bottom = (height + target_height) / 2

        img = img.crop((left, top, right, bottom))
        img.save(output_path, "PNG")
        print(f"Success: Saved to {output_path}")
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python crop_feature_graphic.py <input_path> <output_path>")
    else:
        crop_center(sys.argv[1], sys.argv[2])
