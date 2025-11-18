(ns rle
    (:import
     (java.io FileInputStream FileOutputStream ByteArrayOutputStream)))

(defn read-file-binary [path]
  (with-open [input (FileInputStream. path)]
	     (let [size (.available input)
		  data (byte-array size)]
		  (.read input data)
		  data)))

(defn write-file-binary [path data]
  (with-open [output (FileOutputStream. path)]
	     (.write output data)))

(defn encode [data]
  (let [buffer (ByteArrayOutputStream.)
       len (count data)]
       (loop [i 0 b (seq data) last nil count 0]
	     (if (< i len)
	     (when b
	       (let [byte (first b)]
		    (if (= byte last)
			(if (= count 255)
			    (do
			     (.write buffer (bit-and byte 0xFF))
			     (.write buffer (bit-and count 0xFF))
			     (recur (inc i) (next b) byte 1))
			  (recur (inc i) (next b) byte (inc count)))
		      (do
		       (when last
			 (.write buffer (bit-and last 0xFF))
			 (.write buffer (bit-and count 0xFF)))
		       (recur (inc i) (next b) byte 1)))))
	     (when last (do
			 (.write buffer (bit-and last 0xFF))
			 (.write buffer (bit-and count 0xFF))))))
       (.toByteArray buffer)))

(defn decode [data]
  (when (odd? (count data)) (throw
			     (Exception. "Invalid RLE file: odd number of bytes, missing count for the last value")))
  (let [buffer (java.io.ByteArrayOutputStream.)]
       (loop [b (seq data)]
	     (when b
	       (let [byte (first b)
		    count (first (next b))]
		    (when count
		      (dotimes [_ count] (.write buffer (bit-and byte 0xFF))))
		    (recur (next (next b))))))
       (.toByteArray buffer)))
