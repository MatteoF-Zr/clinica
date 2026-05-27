-- Dados iniciais para teste
INSERT INTO veterinario (nome, especialidade, crmv, login, senha) VALUES 
('Dr. João Silva', 'Clínico Geral', 'CRMV-12345', 'joao', '123456'),
('Dra. Maria Santos', 'Cirurgia', 'CRMV-12346', 'maria', 'senha123'),
('Dr. Pedro Costa', 'Odontologia', 'CRMV-12347', 'pedro', 'abc123');

-- Dados iniciais de animais
INSERT INTO animal (nome, especie, raca, peso, dono, telefone_dono) VALUES 
('Luna', 'Gato', 'Siamês', 4.2, 'Maria Silva', '11988887777'),
('Spike', 'Cachorro', 'Bulldog Inglês', 24.8, 'João Santos', '11999998888'),
('Bella', 'Gato', 'Persa', 3.5, 'Ana Costa', '11997776666'),
('Rex', 'Cachorro', 'Labrador', 28.4, 'Carlos Mendes', '11996665555');
