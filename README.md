# Run-length encoding

Run-length encoding in Clojure.

## Quick Start

```clj
(let [file (read-file-binary "data.bin")]
      (write-file-binary "data.rle.bin" (encode file)))

(let [file (read-file-binary "data.rle.bin")]
	(write-file-binary "data.bin" (decode file)))
```
