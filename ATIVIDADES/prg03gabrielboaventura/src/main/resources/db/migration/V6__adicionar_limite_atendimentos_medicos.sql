/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  gabri
 * Created: 16 de dez. de 2026
 */

ALTER TABLE medicos
ADD COLUMN limite_atendimentos_diarios INT NOT NULL DEFAULT 20;