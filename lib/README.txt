Letakkan file library mysql-connector-j-<versi>.jar di folder ini sebelum menjalankan aplikasi.
Contoh kompilasi dan eksekusi manual dari root folder TMD:

  mkdir out
  javac -d out -cp "lib/*" -sourcepath src src/Main.java src/model/*.java src/presenter/*.java src/view/*.java
  java -cp "out;lib/*" Main
