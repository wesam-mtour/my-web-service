import requests

def keep_alive():
    url = "https://admin:strongpassword123@myspring-app.onrender.com/products"  #  

    try:
        r = requests.get(url, timeout=10)
        print("Ping:", r.status_code)
    except Exception as e:
        print("Error:", e)

if __name__ == "__main__":
    keep_alive()
