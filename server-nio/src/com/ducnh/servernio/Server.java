package com.ducnh.servernio;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {
	public static void main(String[] args) throws IOException {
		System.out.println("Thread: " + Thread.currentThread().getName());
		AtomicInteger totalClient = new AtomicInteger(0);
		ServerSocketChannel serverSocketChannel = null;
		try {
			serverSocketChannel = ServerSocketChannel.open();
			InetAddress inetAddress = InetAddress.getByName("0.0.0.0");
			SocketAddress socketAddress = new InetSocketAddress(inetAddress, 8080);
			serverSocketChannel.bind(socketAddress);

			while (true) {
				SocketChannel clientSocketChannel = serverSocketChannel.accept();
				new Thread(() -> {
					String response;
					System.out.println("Thread: " + Thread.currentThread().getName());
					System.out.println("Connected to client: " + clientSocketChannel);
					System.out.println("Clients: " + totalClient.incrementAndGet());

					try {
						ByteBuffer byteBuffer = ByteBuffer.allocate(1024);

						while (clientSocketChannel.read(byteBuffer) != -1) {
							byteBuffer.flip();
							String clientInput = new String(byteBuffer.array(), 0, byteBuffer.limit()).trim();
							try {
								System.out.println("Client input: " +  clientInput);
								int number = Integer.parseInt(clientInput);
								if (number == 0) {
									System.out.println("Client requested to close connection.");
									break;
								}
								long square = (long)number * number;
								response = String.format("%d square is %d\\r\\n", number, square);
							} catch (NumberFormatException e) {
								response = "Error: " + e.getMessage();
							}
							byteBuffer.clear();
							byteBuffer.put(response.getBytes());
							byteBuffer.flip();
							clientSocketChannel.write(byteBuffer);
							byteBuffer.clear();
						}
					} catch (IOException e) {
						e.printStackTrace();
					} finally {
						totalClient.decrementAndGet();
					}
				}).start();
			}
		} finally {
			if (serverSocketChannel != null) {
				serverSocketChannel.close();
			}
		}
	}
}
