import urllib.request
import os

url = 'https://raw.githubusercontent.com/gradle/gradle/v8.3.0/gradle/wrapper/gradle-wrapper.jar'
dest = 'gradle/wrapper/gradle-wrapper.jar'

os.makedirs(os.path.dirname(dest), exist_ok=True)
print(f"Downloading {url} to {dest}...")
urllib.request.urlretrieve(url, dest)
print("Done.")
