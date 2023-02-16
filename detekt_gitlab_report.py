import xmltodict, json
import hashlib
import collections.abc
import calendar
import time


def map_severity(severity):
    match severity:
        case "codesmell":
            return "critical"
        case "security":
            return "blocker"
        case "style":
            return "major"
        case "warning":
            return "blocker"
        case "security":
            return "critical"
        case _:
            return "info"


def parse_xml(file):
    xml = file.read()
    report = xmltodict.parse(xml)
    code_climate = []
    if not "file" in report["checkstyle"]:
        return code_climate
    files = report["checkstyle"]["file"]
    if not isinstance(files, collections.abc.Sequence):
        files = [files]
    for file in files:
        path = str(file["@name"]).split("app-android-moninter/")[1]
        errors = file["error"]
        if not isinstance(errors, collections.abc.Sequence):
            errors = [errors]
        for error in errors:
            rule = str(error["@source"])
            try:
                rule = str(error["@source"]).split(".")[1]
            except:
                print("rule fetching fail")
            lines = {
                "begin": int(error["@line"])
            }
            location = {
                "path": path,
                "lines": lines
            }
            result = {
                "severity": str.upper(map_severity(error["@severity"])),
                "description": rule + "\n" + error['@message'],
                "fingerprint": hashlib.md5((str(error) + str(path)).encode()).hexdigest(),
                "location": location
            }
            code_climate.append(result)
    return code_climate


def create_file(output):
    with open('./gl-code-quality-report.json', 'w') as json_file:
        json.dump(output, json_file)


if __name__ == "__main__":
    create_file(
        parse_xml(file=open("domain/build/reports/detekt/detekt.xml", "r")) +
        parse_xml(file=open("app/build/reports/detekt/detekt.xml", "r")) +
        parse_xml(file=open("data/build/reports/detekt/detekt.xml", "r")))
