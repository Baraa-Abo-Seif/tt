# pip install opencv-python
# pip install opencv-contrib-python


import cv2
from dataTraining import DataTraining
from ultralytics import YOLO


class TestModel:

    """
    
    Task: Capture each frame from the camera
    Return: Frame after prediction
    
    """
    def __init__(self, trainer=None):
        if isinstance(trainer, DataTraining):
            self.trainer = trainer
        else:
            self.trainer = DataTraining()
        self.recognizer = cv2.face.LBPHFaceRecognizer_create()
        self.faceDetect = YOLO('static/yolov8n-face.pt')
        self.frame = None
        self.set_recognizer()
        self.warm_up_model()


    def set_recognizer(self):
        self.recognizer.read("model/Trainer.yml")


    def warm_up_model(self):

        """

        Task: Load the YOLO model using a dummy image
        
        """
        dummy_image = cv2.imread('static/dummy.jpg')
        if dummy_image is not None:
            self.faceDetect.predict(dummy_image)

    def preprocess_image(self, image):
        gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
        gray = cv2.equalizeHist(gray)
        return gray
    
    def set_frame(self, frame):
        self.frame = frame

    def get_frame(self):
        return self.frame

    def start_testing(self, frame):  
        results = self.faceDetect.predict(frame)
            
        for result in results:

            boxes = result.boxes
            for box in boxes:
                b = box.xyxy[0].cpu().numpy().astype(int)  
                x1, y1, x2, y2 = b
                face = frame[y1:y2, x1:x2]  
                gray_face = self.preprocess_image(face)  
                serial, conf = self.recognizer.predict(gray_face)
                if conf < 70 and serial < len(self.trainer.collecter.listOfNames) and serial > -1:
                    name = self.trainer.collecter.listOfNames[serial]
                else:
                    name = "Unknown"

                # Draw the bounding box
                cv2.rectangle(frame, (x1, y1), (x2, y2), (0, 0, 255), 1)
                # Draw the label background rectangle
                cv2.rectangle(frame, (x1, y1 - 40), (x2, y1), (50, 50, 255), -1)
                # Draw the label text
                cv2.putText(frame, name, (x1, y1 - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.8, (255, 255, 255), 2)

        self.set_frame(frame)

        return "Testing Completed."
    


