"""
check_data.py -- Step 1: verify the OULAD download.

Run from the project root:
    python research/check_data.py

Produces:
    research/outputs/dataset_summary.csv
"""

from pathlib import Path
import pandas as pd

DATA = Path(r"C:\Users\parvadesh\datasets\oulad")
OUT = Path(__file__).resolve().parent / "outputs"

FILES = [
    "courses",
    "assessments",
    "vle",
    "studentInfo",
    "studentRegistration",
    "studentAssessment",
    "studentVle",
]

# studentVle is 10.6M rows, so we give it compact dtypes to keep RAM low.
VLE_DTYPES = {
    "code_module": "category",
    "code_presentation": "category",
    "id_student": "int32",
    "id_site": "int32",
    "date": "int16",
    "sum_click": "int16",
}


def rule(title):
    print()
    print("=" * 62)
    print(title)
    print("=" * 62)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    tables = {}

    rule("LOADING FILES")
    for name in FILES:
        path = DATA / f"{name}.csv"
        if not path.exists():
            print(f"  MISSING: {path}")
            return
        if name == "studentVle":
            df = pd.read_csv(path, dtype=VLE_DTYPES)
        else:
            df = pd.read_csv(path)
        tables[name] = df
        print(f"  {name:22s} rows={len(df):>10,}  cols={df.shape[1]}")

    info = tables["studentInfo"]
    vle = tables["studentVle"]

    rule("TARGET VARIABLE: final_result")
    counts = info["final_result"].value_counts()
    for label, n in counts.items():
        print(f"  {label:12s} {n:>7,}  ({n / len(info) * 100:5.1f}%)")

    rule("SCALE")
    total_clicks = int(vle["sum_click"].sum())
    print(f"  modules           : {info['code_module'].nunique()}")
    print(f"  presentations     : {info['code_presentation'].nunique()}")
    print(f"  student records   : {len(info):,}")
    print(f"  unique students   : {info['id_student'].nunique():,}")
    print(f"  VLE interaction rows: {len(vle):,}")
    print(f"  total clicks      : {total_clicks:,}")

    summary = pd.DataFrame(
        {
            "item": [
                "student_records",
                "unique_students",
                "modules",
                "presentations",
                "vle_interaction_rows",
                "total_clicks",
            ],
            "value": [
                len(info),
                info["id_student"].nunique(),
                info["code_module"].nunique(),
                info["code_presentation"].nunique(),
                len(vle),
                total_clicks,
            ],
        }
    )
    out_file = OUT / "dataset_summary.csv"
    summary.to_csv(out_file, index=False)
    print(f"\nSaved -> {out_file}")


if __name__ == "__main__":
    main()
