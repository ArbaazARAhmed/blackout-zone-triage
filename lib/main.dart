import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() => runApp(BlackoutApp());

class BlackoutApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData.dark().copyWith(scaffoldBackgroundColor: Colors.black),
      home: TriageDashboard(),
    );
  }
}

class TriageDashboard extends StatefulWidget {
  @override
  _TriageDashboardState createState() => _TriageDashboardState();
}

class _TriageDashboardState extends State<TriageDashboard> {
  // 1. THIS IS THE CONNECTION TO YOUR KOTLIN CODE
  static const platform = MethodChannel('com.blackoutzone/triage');
  
  final TextEditingController _controller = TextEditingController();
  String _aiResponse = "AWAITING SYMPTOMS...";
  bool _isLoading = false;

  // 2. THE FUNCTION THAT SENDS DATA TO GEMMA 4
  Future<void> _analyzeSymptoms() async {
    setState(() { _isLoading = true; _aiResponse = "ANALYZING OFFLINE..."; });
    
    try {
      // Change 'symptoms' to 'prompt' to match your Kotlin code
final String result = await platform.invokeMethod('analyzeSymptoms', {
  'prompt': _controller.text, 
});
      setState(() { _aiResponse = result; _isLoading = false; });
    } on PlatformException catch (e) {
      setState(() { _aiResponse = "ERROR: ${e.message}"; _isLoading = false; });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("BLACKOUT TRIAGE"), backgroundColor: Colors.black),
      body: Padding(
        padding: EdgeInsets.all(20),
        child: Column(
          children: [
            TextField(
              controller: _controller,
              maxLines: 4,
              decoration: InputDecoration(
                hintText: "Describe the injury (e.g., Deep cut on thigh, heavy bleeding)",
               filled: true, fillColor: Colors.black.withOpacity(0.1), border: OutlineInputBorder(),
              ),
            ),
            SizedBox(height: 20),
            ElevatedButton(
              onPressed: _isLoading ? null : _analyzeSymptoms,
              child: Text(_isLoading ? "ENGINE PROCESSING..." : "RUN AI ANALYSIS"),
              style: ElevatedButton.styleFrom(backgroundColor: Colors.redAccent),
            ),
            SizedBox(height: 40),
            Container(
              padding: EdgeInsets.all(15),
              width: double.infinity,
              decoration: BoxDecoration(border: Border.all(color: Colors.green), borderRadius: BorderRadius.circular(8)),
              child: Text(_aiResponse, style: TextStyle(color: Colors.green, fontSize: 16, fontFamily: 'Courier')),
            ),
          ],
        ),
      ),
    );
  }
}