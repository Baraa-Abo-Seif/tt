import mysql.connector
import numpy as np
import secrets
import cv2

class Database:

    def __init__(self):
        self.connection = mysql.connector.connect(
        host="localhost",
        user="root",
        password="1111",
        database="alzheimer_aid"
        
    )
        
    def add_user(self, user_name, password, email):
        sql_formula = """
        INSERT INTO table_user (username, passw, email) 
        VALUES (%s, %s, %s);
        """
        user = (user_name, password, email)
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, user)
        self.connection.commit()

    def check_username_exist(self, user_name):
        sql_formula = "SELECT * FROM table_user WHERE username = %s"
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (user_name,))
        result = mycursor.fetchone()
        if result:
            return True
        return False
    
    def check_password(self, user_name, password):
        if self.check_username_exist(user_name):
            sql_formula = "SELECT passw FROM table_user WHERE username = %s"
            mycursor = self.connection.cursor()
            mycursor.execute(sql_formula, (user_name,))
            result = mycursor.fetchone()
            
            if result and result[0] == password:
                return True  
            else:
                return False  
        else:
            return False
        
    def generate_token(self):
        token = secrets.token_hex(16)  # Generates a 32-character token
        return token
    
    def add_user_token(self, token, user_id):
        sql_formula = """
        INSERT INTO table_token (token, user_id) 
        VALUES (%s, %s);
        """
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (token, user_id))
        self.connection.commit()

    def check_token(self, token):
        sql_formula = "SELECT * FROM table_token WHERE token = %s"
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (token,))
        result = mycursor.fetchone()
        if result:
            return True
        return False
    
    def login(self, user_name, password):
        if self.check_password(user_name, password):
            token = self.generate_token()
            id = self.get_user_id_from_username(username=user_name)
            self.add_user_token(token, id)
            return token
        else:
            return None
        

    def logout(self, token):
        # Set the token to NULL when logging out
        sql_formula = "DELETE FROM table_token WHERE token = %s"
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (token,))
        self.connection.commit()

    
    def get_user_id_from_username(self, username):
        sql_formula = "SELECT user_id FROM table_user WHERE username = %s"
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (username,))
        result = mycursor.fetchone()
        if result:
            return result[0] 
        return None


    def get_user_id_from_token(self, token):
        if(self.check_token(token)):
            sql_formula = "SELECT user_id FROM table_token WHERE token = %s"
            mycursor = self.connection.cursor()
            mycursor.execute(sql_formula, (token,))
            result = mycursor.fetchone()
            if result:
                return result[0] 
        return None
    
    def add_care_giver(self, token, name, email, number, image):
        if(self.check_token(token)):
            user_id = self.get_user_id_from_token(token)
            _, buffer = cv2.imencode('.png', image)
            image_binary = buffer.tobytes()
            sql_formula = """
            INSERT INTO care_giver (care_giver_name, email, phone_no, image, user_id)
            VALUES (%s, %s, %s, %s, %s)
            """
            mycursor = self.connection.cursor()
            mycursor.execute(sql_formula, (name, email, number, image_binary, user_id))
            self.connection.commit()

    
    def get_image(self, care_giver_id):
        sql_formula = "SELECT image FROM care_giver WHERE care_giver_id = %s"
        mycursor = self.connection.cursor()
        mycursor.execute(sql_formula, (care_giver_id,))
        result = mycursor.fetchone()
            
        if result and result[0]:
            image_binary = result[0]
            image_np = cv2.imdecode(np.frombuffer(image_binary, np.uint8), cv2.IMREAD_COLOR)
            return image_np  
        
        return None

    def add_medicine(self, token, med_name, pills_no):
        if (self.check_token(token)):
            user_id = self.get_user_id_from_token(token)
            sql_formula = """
            INSERT INTO medicine (med_name, pills_no, user_id) 
            VALUES (%s, %s, %s);
            """
            mycursor = self.connection.cursor()
            mycursor.execute(sql_formula, (med_name, pills_no, user_id))
            self.connection.commit()

    
