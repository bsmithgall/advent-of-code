(ns aoc.util
  (:require
   [clojure.java.io :as io]
   [clojure.string :as str]))

(defn input [day]
  (->
   (format "inputs/day%02d.txt" day)
   io/resource
   slurp
   str/trim-newline))
