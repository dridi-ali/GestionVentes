USE GestionVentes;
GO

UPDATE UTILISATEUR
SET mot_de_passe = LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'admin123'), 2))
WHERE email = 'admin@test.com';

INSERT INTO UTILISATEUR(nom, prenom, email, mot_de_passe, role) VALUES
('Ben Ali', 'Sami',  'commercial@test.com', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'test123'), 2)), 'COMMERCIAL'),
('Trabelsi','Leila', 'magasinier@test.com', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'test123'), 2)), 'MAGASINIER'),
('Gharbi',  'Nour',  'comptable@test.com',  LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'test123'), 2)), 'COMPTABLE');

SELECT email, role, LEN(mot_de_passe) AS longueur FROM UTILISATEUR;