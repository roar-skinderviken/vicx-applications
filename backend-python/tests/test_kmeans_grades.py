import unittest
from unittest.mock import patch

from src.kmeans_grades import map_scores_to_grades


class TestKmeansGrades(unittest.TestCase):
    def test_map_scores_to_grades_given_valid_input_expect_result(self):
        with patch("src.kmeans_grades.KMeans") as kmeans_class:
            kmeans = kmeans_class.return_value
            kmeans.labels_ = [4, 3, 2, 1, 1, 0]
            kmeans.cluster_centers_ = [[99], [90.5], [65], [60], [30]]
            result = map_scores_to_grades(
                fail_score=30,
                max_score=100,
                scores=[20, 30, 60, 65, 90, 91, 99],
                max_iter=300,
            )

        self.assertEqual(
            {
                20: "F",
                30: "E",
                60: "D",
                65: "C",
                90: "B",
                91: "B",
                99: "A"
            }, result)

    def test_map_scores_to_grades_given_duplicate_scores_expect_result(self):
        with patch("src.kmeans_grades.KMeans") as kmeans_class:
            kmeans = kmeans_class.return_value
            kmeans.labels_ = [1, 1, 1, 1, 1, 0]
            kmeans.cluster_centers_ = [[82], [80], [79], [78], [77]]
            result = map_scores_to_grades(
                fail_score=30,
                max_score=100,
                scores=[80, 80, 80, 80, 80, 82],
                max_iter=300,
            )

        self.assertEqual({80: 'B', 82: 'A'}, result)

    def test_map_scores_to_grades_given_failed_scores_only_expect_error(self):
        result = map_scores_to_grades(
            fail_score=30,
            max_score=100,
            scores=[20],
            max_iter=300,
        )

        self.assertEqual(
            {"error": "Not enough passing grades to assign A, B, C, D, E."},
            result,
        )

    def test_map_scores_to_grades_given_no_scores_expect_error(self):
        result = map_scores_to_grades(
            fail_score=30,
            max_score=100,
            scores=[],
            max_iter=300,
        )

        self.assertEqual(
            {"error": "Not enough passing grades to assign A, B, C, D, E."},
            result,
        )


if __name__ == '__main__':
    unittest.main()
