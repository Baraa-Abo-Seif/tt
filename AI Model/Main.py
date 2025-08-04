# pip install fastapi
# pip install uvicorn
# pip install python-multipart
# pip install 'uvicorn[standard]'
# pip install websockets wsproto



"""

Task: Upload the AI model to the server (specific functions)


"""


# يارب يشتغل

from fastapi import FastAPI, BackgroundTasks, WebSocket, WebSocketDisconnect, HTTPException, UploadFile, File, Form
from dataCollect import DataCollect
from dataTraining import DataTraining
from database import Database
from testModel import TestModel
import numpy as np
import uvicorn
import base64
import cv2

app = FastAPI()


class ConnectionManager:
    def __init__(self):
        self.active_connections: dict[int, dict[str, WebSocket]] = {}

    async def connect(self, websocket: WebSocket, client_id: int, device_name: str):
        await websocket.accept()
        if client_id not in self.active_connections:
            self.active_connections[client_id] = {}
        self.active_connections[client_id][device_name] = websocket

    def disconnect(self, client_id: int, device_name: str):
        if client_id in self.active_connections:
            if device_name in self.active_connections[client_id]:
                del self.active_connections[client_id][device_name]
            if not self.active_connections[client_id]: 
                del self.active_connections[client_id]

    async def send_message(self, message: str, client_id: int, device_name: str):
        if client_id in self.active_connections and device_name in self.active_connections[client_id]:
            websocket = self.active_connections[client_id][device_name]
            await websocket.send_text(message)

    async def broadcast(self, message: str):
        for client_devices in self.active_connections.values():
            for websocket in client_devices.values():
                await websocket.send_text(message)


data_collector = DataCollect()
trainer = DataTraining(data_collector,5)
tester = TestModel(trainer)
manager = ConnectionManager()

@app.post("/collect/")
async def collect_data(background_tasks: BackgroundTasks, file: UploadFile = File(...)):
    contents = await file.read()
    np_img = np.frombuffer(contents, np.uint8)
    img = cv2.imdecode(np_img, cv2.IMREAD_COLOR)

    if img is None:
        raise HTTPException(status_code=400, detail="Invalid image data")
    
    background_tasks.add_task(data_collector.collect, img)
    return {"result": "Data collection started in background"}

@app.post("/train/")
async def train_model():
    trainer.train()
    return {"result": "Training complete"}

@app.post("/test/")
async def test_model(background_tasks: BackgroundTasks, file: UploadFile = File(...)):
    contents = await file.read()
    np_img = np.frombuffer(contents, np.uint8)
    img = cv2.imdecode(np_img, cv2.IMREAD_COLOR)

    
    if img is None:
        raise HTTPException(status_code=400, detail="Invalid image data")
    
    
    background_tasks.add_task(tester.start_testing, img)
    return {"result": "Testing started in background"}

@app.post("/add_name/{name}")
async def add_name(name: str):
    data_collector.add_name(name)
    return {"result": f"Name '{name}' added"}

@app.post("/set_recognizer/")
async def set_recognizer():
    tester.set_recognizer()
    return {"result": f"setting complete"}

@app.get("/get_count/")
async def get_count():
    return {"count": data_collector.get_Count()}

@app.get("/get_frame/")
async def get_frame():
    frame = tester.get_frame()
    if frame is None:
        print("No frame available")
        raise HTTPException(status_code=404, detail="No frame available")

    _, buffer = cv2.imencode('.jpg', frame)
    if buffer is None:
        print("Failed to encode frame")
        raise HTTPException(status_code=500, detail="Failed to encode frame")

    encoded_image = base64.b64encode(buffer).decode('utf-8')
    print(f"Frame size: {len(encoded_image)} bytes")

    return {"result": encoded_image}


@app.websocket("/ws/{client_id}/{device_name}")
async def websocket_endpoint(websocket: WebSocket, client_id: int, device_name: str):
    await manager.connect(websocket, client_id, device_name)
    try:
        while True:
            # Receive message from the sender device
            data = await websocket.receive_text()

            # Parse message: for example, assuming the message format is "receiver_device_name: message"
            if ":" in data:
                receiver_device_name, message = data.split(":", 1)
                
                # Send message to the receiver device
                await manager.send_message(message, client_id, receiver_device_name.strip())
            else:
                await websocket.send_text("Invalid message format. Use: receiver_device_name: message")
    except WebSocketDisconnect:
        manager.disconnect(client_id, device_name)


db = Database()

@app.post("/create_account/{username}/{password}/{email}")
async def create_account(username: str, password: str, email: str):
    if db.check_username_exist(username):
        raise HTTPException(status_code=400, detail="Username already exists.")
    db.add_user(username, password, email)
    return {"message": "User created successfully."}

@app.post("/login/{username}/{password}")
async def login(username: str, password: str):
    result = db.login(username, password)
    if result == None:
        raise HTTPException(status_code=401, detail="Incorrect username or password.")
    print(result)
    return {"result": result}

@app.post("/check_token/{token}")
async def check_token(token: str):
    if not db.check_token(token):
        raise HTTPException(status_code=401, detail="Incorrect username or password.")
    return {"message": "result"}

@app.post("/logout/{token}")
async def logout(token: str):
    db.logout(token)
    return {"message": "Logged out successfully."}

@app.post("/add_care_giver")
async def add_care_giver(
    token: str = Form(...),
    name: str = Form(...),
    email: str = Form(...),
    number: str = Form(...),
    file: UploadFile = File(...)
):

    if not db.check_token(token):
        raise HTTPException(status_code=401, detail="Invalid token.")
    
    image_bytes = await file.read()
    image_np = np.frombuffer(image_bytes, np.uint8)
    image = cv2.imdecode(image_np, cv2.IMREAD_COLOR)
    cv2.imwrite('x.png',image)
    
    if image is None:
        raise HTTPException(status_code=400, detail="Invalid image file.")
    
    number = int(number)

    db.add_care_giver(token, name, email, number, image)
    
    return {"message": "Caregiver added successfully."}

@app.post("/add_medicine/{token}/{med_name}/{pills_no}")
async def add_medicine(token: str, med_name: str, pills_no: int):
    print("here7")
    if not db.check_token(token):
        raise HTTPException(status_code=401, detail="Invalid token.")
    
    db.add_medicine(token,med_name, pills_no)
    return {"message": "Medicine added successfully."}


if __name__ == "__main__":
    uvicorn.run(app, host="192.168.100.55", port=8000)      # change to your ip address
