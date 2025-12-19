import Foundation

enum LogLevel: String {
    case debug = "DEBUG"
    case info = "INFO"
    case warning = "WARN"
    case error = "ERROR"
}

class Logger {
    static func d(_ tag: String, _ message: String) {
        log(level: .debug, tag: tag, message: message)
    }
    
    static func i(_ tag: String, _ message: String) {
        log(level: .info, tag: tag, message: message)
    }
    
    static func w(_ tag: String, _ message: String) {
        log(level: .warning, tag: tag, message: message)
    }
    
    static func e(_ tag: String, _ message: String, _ error: Error? = nil) {
        var fullMessage = message
        if let error = error {
            fullMessage += " | Error: \(error.localizedDescription)"
        }
        log(level: .error, tag: tag, message: fullMessage)
    }
    
    private static func log(level: LogLevel, tag: String, message: String) {
        let timestamp = ISO8601DateFormatter().string(from: Date())
        print("[\(timestamp)] [\(level.rawValue)] [\(tag)]: \(message)")
    }
}
