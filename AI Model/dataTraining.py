# pip install Pillow

import cv2
import numpy as np
from dataCollect import DataCollect


class DataTraining:


    """
    Task: Training AI Model on Dataset (Faces)
    
    """


    def __init__(self, collecter=None, epochs=1):
        if isinstance(collecter, DataCollect):
            self.collecter = collecter
        else:
            self.collecter = DataCollect()
        self.epochs = epochs
        self.recognizer = cv2.face.LBPHFaceRecognizer_create()


    def train(self):
        faces, ids = self.collecter.get_Face_ID()

        ids = np.array(ids, np.int32)


        if len(ids) == 0 or len(faces) == 0:
            return "Training failed: No data."
        
        if len(faces) != len(ids):
            return "Training failed: The number of faces and IDs do not match."

        for epoch in range(self.epochs):
            self.recognizer.train(faces, ids)

        self.recognizer.write("model/Trainer.yml")
        self.collecter.change_ID()
        self.collecter.clear_Face_ID()
        self.collecter.reset_Count()
        print("Training Completed.")
        return "Training Completed."

