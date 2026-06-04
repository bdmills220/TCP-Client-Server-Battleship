# Developer: Brady Mills
# Project: Battleship Server
# Last Updated Date: 12/1/2025
# Description: Hosts Battleship game sessions by managing client connections, generating randomized game boards, processing player guesses, tracking ship status, and communicating results through TCP sockets.

from socket import *
import random

# TCP port number the server listens on
PORT = 6789

# Size of the Battleship board (10x10)
BOARD_SIZE = 10

# Load ship information from file
def load_fleet(filename):
    # Reads ship names and lengths from a file, returns a dictionary mapping ship names to ship lengths
    fleet = {}

    with open(filename, "r") as file:
        for line in file:
            line = line.strip()

            # Ignore empty lines in the file
            if line == "":
                continue

            name, length = line.split()
            fleet[name] = int(length)

    return fleet

# Create a new game board and place ships randomly
def setup_game(fleet):
    # Create an empty board filled with '.'
    board = [['.' for _ in range(BOARD_SIZE)] for _ in range(BOARD_SIZE)]

    # Dictionary storing ship info by ship ID
    ships = {}
    ship_id = 1

    # Place each ship in the fleet
    for ship_name, ship_length in fleet.items():
        placed = False

        # Keep attempting placement until successful
        while not placed:
            horizontal = random.choice([True, False])

            if horizontal:
                # Random horizontal placement
                row = random.randint(0, BOARD_SIZE - 1)
                col = random.randint(0, BOARD_SIZE - ship_length)

                # Check that all required cells are empty
                if all(board[row][col + i] == '.' for i in range(ship_length)):
                    for i in range(ship_length):
                        board[row][col + i] = str(ship_id)

                    # Store ship metadata
                    ships[ship_id] = {
                        "name": ship_name,
                        "health": ship_length,
                        "cells": [(row, col + i) for i in range(ship_length)]
                    }
                    placed = True
            else:
                # Random vertical placement
                row = random.randint(0, BOARD_SIZE - ship_length)
                col = random.randint(0, BOARD_SIZE - 1)

                if all(board[row + i][col] == '.' for i in range(ship_length)):
                    for i in range(ship_length):
                        board[row + i][col] = str(ship_id)

                    ships[ship_id] = {
                        "name": ship_name,
                        "health": ship_length,
                        "cells": [(row + i, col) for i in range(ship_length)]
                    }
                    placed = True

        ship_id += 1

    return board, ships

# Handle a single client game session
def handle_client(connection, address):
    try:
        # Set up a new game for this client
        board, ships = setup_game(fleet)
        ships_left = len(ships)

        # Inform client of connection
        connection.send(b"WELCOME\n")

        while True:
            try:
                # Receive command from client
                data = connection.recv(2048)
                if not data:
                    print(f"Client {address} disconnected")
                    break

                parts = data.decode().strip().split()
                command = parts[0]

                if command == "GUESS":
                    # Parse guessed coordinates
                    row, col = int(parts[1]), int(parts[2])

                    # Check if a ship occupies the guessed cell
                    if board[row][col].isdigit():
                        ship = ships[int(board[row][col])]
                        ship["health"] -= 1
                        board[row][col] = 'X'
                        connection.send(b"RESULT HIT\n")

                        # If ship health reaches zero, it is sunk
                        if ship["health"] == 0:
                            ships_left -= 1
                            coords = ";".join(f"{r},{c}" for r, c in ship["cells"])
                            message = f"SUNK {ship['name']} {coords}\n"
                            connection.send(message.encode())

                            # End game if all ships are sunk
                            if ships_left == 0:
                                connection.send(b"GAME_OVER\n")
                                break
                    else:
                        # Guess missed all ships
                        connection.send(b"RESULT MISS\n")

                elif command == "QUIT":
                    # Client requested to quit the game
                    print(f"Client {address} quit the game")
                    break

            except ConnectionResetError:
                print(f"Client {address} unexpectedly disconnected")
                break

    finally:
        # Close the connection with the client
        connection.close()
        print(f"Client session with {address} ended")

# Load fleet information once at server startup
fleet = load_fleet("boats.txt")

# Create TCP socket
server_socket = socket(AF_INET, SOCK_STREAM)

# Bind socket to port and listen for connections
server_socket.bind(("", PORT))
server_socket.listen(1)

print("Battleship Server")
print("Listening on port", PORT)
print("Server Address:", gethostbyname(gethostname()))
print("Waiting for connection...\n")

# Accept incoming client connections
while True:
    client_socket, client_address = server_socket.accept()
    print("Connected from", client_address)
    handle_client(client_socket, client_address)
