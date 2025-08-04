# pip install opencv-python
# pip install opencv-contrib-python
# pip install ultralytics


import cv2
import numpy as np
from ultralytics import YOLO

class DataCollect:


    """
    Task: Collect datasets (faces from images of a specific person)

    """

    ID = 0
    listOfNames = []

    def __init__(self):
        self.faceDetect = YOLO('static/yolov8n-face.pt')
        self.Faces = []
        self.IDs = []
        self.count = 0   # Number of faces

    def add_Face_ID(self, face):

        """

        Task: Add collected face and its ID to Faces and ID lists.
        Param: Collected face


        """

        face_np = np.array(face, 'uint8')
        self.Faces.append(face_np)
        self.IDs.append(int(DataCollect.ID))

    def clear_Face_ID(self):
        self.Faces.clear()
        self.IDs.clear()

    def get_Face_ID(self):
        return self.Faces , self.IDs

    def preprocess_image(self, face):

        """
        Task: Preprocess image (grayscale and histogram scaling)
        Param: Collected face
        
        """

        gray = cv2.cvtColor(face, cv2.COLOR_BGR2GRAY)
        gray = cv2.equalizeHist(gray)
        return gray
    
    def add_name(self, name):
        print("Name add "+str(name)+" ID :"+str(self.ID))
        DataCollect.listOfNames.append(name)

    def change_ID(self):
        DataCollect.ID += 1

    def get_Count(self):
        return self.count
    
    def reset_Count(self):
        self.count = 0    # reset count for new person
    
    def collect(self, frame):

        """
        Task: Detect the face in the frame
        Param: Collected frame from the camera
        
        """
        
        if frame is None:
            print("No frame provided")
            return
                  
        results = self.faceDetect.predict(frame)

        for result in results:
            boxes = result.boxes

            for box in boxes:
                print("I find face")
                self.count += 1
                b = box.xyxy[0].cpu().numpy().astype(int)  
                x1, y1, x2, y2 = b
                face = frame[y1:y2, x1:x2]  
                gray_face = self.preprocess_image(face)
                self.add_Face_ID(gray_face)
                cv2.rectangle(frame, (x1, y1), (x2, y2), (50, 50, 255), 1)
                print(f"Save : image{self.collect}")
                

            
