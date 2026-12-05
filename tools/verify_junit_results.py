#!/usr/bin/env python3
from __future__ import annotations
import argparse, glob, sys, xml.etree.ElementTree as ET
from pathlib import Path

def local(tag): return tag.rsplit("}",1)[-1]

def summarize(directory):
    reports=sorted(glob.glob(str(directory/"TEST-*.xml")))
    if not reports: raise ValueError(f"No JUnit XML reports found in {directory}")
    totals=[0,0,0,0]
    for report in reports:
        root=ET.parse(report).getroot()
        suites=[root] if local(root.tag)=="testsuite" else [x for x in list(root) if local(x.tag)=="testsuite"] if local(root.tag)=="testsuites" else []
        if not suites: raise ValueError(f"No testsuite in {report}")
        for suite in suites:
            cases=[x for x in list(suite) if local(x.tag)=="testcase"]
            if not cases: raise ValueError(f"No testcase elements in {report}")
            counts=[len(cases),0,0,0]
            for case in cases:
                outcomes={local(x.tag) for x in list(case)}
                if sum(x in outcomes for x in ("failure","error","skipped"))>1: raise ValueError("conflicting testcase outcomes")
                counts[1]+=int("failure" in outcomes); counts[2]+=int("error" in outcomes); counts[3]+=int("skipped" in outcomes)
            for key,actual in zip(("tests","failures","errors","skipped"),counts):
                if key in suite.attrib and int(suite.attrib[key])!=actual: raise ValueError(f"{key} summary mismatch in {report}")
            totals=[a+b for a,b in zip(totals,counts)]
    return len(reports),totals

def main():
    p=argparse.ArgumentParser(); p.add_argument("--report-dir",type=Path,required=True); p.add_argument("--minimum",type=int,default=16); a=p.parse_args()
    try: count,t=summarize(a.report_dir)
    except (OSError,ValueError,ET.ParseError) as e: print(f"FAIL: {e}",file=sys.stderr); return 2
    tests,failures,errors,skipped=t; executed=tests-skipped
    print(f"JUnit reports={count} total={tests} executed={executed} failures={failures} errors={errors} skipped={skipped}")
    if a.minimum<1 or executed<a.minimum or failures or errors: print("FAIL: JUnit execution gate",file=sys.stderr); return 1
    print("PASS: JUnit execution gate"); return 0
if __name__=="__main__": raise SystemExit(main())
